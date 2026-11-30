package com.omnicast.remote.engine

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import com.omnicast.remote.model.ConnectionTestResult
import com.omnicast.remote.model.DiscoveredLanTv
import com.omnicast.remote.model.PingSampleStatus
import com.omnicast.remote.model.TVProtocol
import com.omnicast.remote.model.TcpPingSample
import com.omnicast.remote.model.TvProbeResult
import com.omnicast.remote.model.VizioPairingChallenge
import com.omnicast.remote.model.VizioPairingResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.ConnectException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlin.math.roundToInt

object WifiTvController {

    private val vizioPorts = setOf(7345, 9000)
    private val allowedPorts = setOf(8060, 8008, 8001, 8002, 3000, 7345, 9000, 6466, 80)

    fun isPrivateLanIpv4(ip: String): Boolean {
        val parts = ip.trim().split(".")
        if (parts.size != 4) return false
        val octets = parts.map { it.toIntOrNull() ?: return false }
        if (octets.any { it !in 0..255 }) return false
        val a = octets[0]
        val b = octets[1]
        return a == 10 || (a == 172 && b in 16..31) || (a == 192 && b == 168)
    }

    private fun createLocalVizioSslContext(): SSLContext {
        val trustManager = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        return SSLContext.getInstance("TLS").apply {
            init(null, arrayOf<TrustManager>(trustManager), SecureRandom())
        }
    }

    private fun openVizioLanConnection(
        ip: String,
        port: Int,
        path: String,
        method: String,
        authToken: String? = null,
        timeoutMs: Int = 2000
    ): HttpsURLConnection? {
        if (!isPrivateLanIpv4(ip) || port !in vizioPorts) return null
        val cleanIp = ip.trim()
        val url = URL("https://$cleanIp:$port$path")
        val sslContext = createLocalVizioSslContext()
        return (url.openConnection() as HttpsURLConnection).apply {
            sslSocketFactory = sslContext.socketFactory
            setHostnameVerifier { hostname, _ -> hostname == cleanIp && isPrivateLanIpv4(hostname) }
            requestMethod = method
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/json")
            if (!authToken.isNullOrBlank()) {
                setRequestProperty("AUTH", authToken.trim())
            }
            if (method == "PUT" || method == "POST") {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
    }

    suspend fun pingTcpLatency(
        ip: String,
        port: Int,
        attempts: Int = 3
    ): ConnectionTestResult = withContext(Dispatchers.IO) {
        val cleanIp = ip.trim()
        val probeCount = attempts.coerceIn(1, 4)
        if (!isPrivateLanIpv4(cleanIp) || port !in allowedPorts) {
            return@withContext ConnectionTestResult(
                ok = false,
                reachable = false,
                hostReachable = false,
                portOpen = false,
                ip = cleanIp,
                port = port,
                attempts = probeCount,
                received = 0,
                packetLossPct = 100,
                minMs = null,
                avgMs = null,
                maxMs = null,
                samples = emptyList(),
                diagnostic = "Enter a valid private LAN IPv4 address (192.168.x.x, 10.x.x.x, or 172.16-31.x.x) and supported TV port."
            )
        }

        val samples = mutableListOf<TcpPingSample>()
        for (seq in 1..probeCount) {
            val startNs = System.nanoTime()
            val socket = Socket()
            val sample = try {
                socket.connect(InetSocketAddress(cleanIp, port), 1000)
                val ms = ((System.nanoTime() - startNs) / 1_000_000.0 * 10).roundToInt() / 10.0
                TcpPingSample(seq, ok = true, hostReachable = true, portOpen = true, latencyMs = ms, status = PingSampleStatus.OPEN)
            } catch (_: SocketTimeoutException) {
                TcpPingSample(seq, ok = false, hostReachable = false, portOpen = false, latencyMs = null, status = PingSampleStatus.TIMEOUT)
            } catch (e: ConnectException) {
                val ms = ((System.nanoTime() - startNs) / 1_000_000.0 * 10).roundToInt() / 10.0
                val refused = e.message?.contains("ECONNREFUSED", ignoreCase = true) == true ||
                    e.message?.contains("refused", ignoreCase = true) == true
                if (refused) {
                    TcpPingSample(seq, ok = false, hostReachable = true, portOpen = false, latencyMs = ms, status = PingSampleStatus.REFUSED)
                } else {
                    TcpPingSample(seq, ok = false, hostReachable = false, portOpen = false, latencyMs = null, status = PingSampleStatus.UNREACHABLE)
                }
            } catch (_: Exception) {
                TcpPingSample(seq, ok = false, hostReachable = false, portOpen = false, latencyMs = null, status = PingSampleStatus.UNREACHABLE)
            } finally {
                try {
                    socket.close()
                } catch (_: Exception) {
                }
            }
            samples.add(sample)
        }

        val responded = samples.filter { it.hostReachable && it.latencyMs != null }
        val openCount = samples.count { it.portOpen }
        val latencies = responded.mapNotNull { it.latencyMs }
        val minMs = latencies.minOrNull()
        val maxMs = latencies.maxOrNull()
        val avgMs = if (latencies.isNotEmpty()) {
            (latencies.average() * 10).roundToInt() / 10.0
        } else null
        val lossPct = (((probeCount - responded.size).toDouble() / probeCount) * 100).roundToInt()
        val hostReachable = responded.isNotEmpty()
        val portOpen = openCount > 0

        val diagnostic = when {
            portOpen -> "TV control port $port is open and responding (${avgMs} ms avg)."
            hostReachable -> "Host $cleanIp responded (${avgMs} ms), but port $port is closed. Ensure Quick Start power mode is enabled or verify the TV port."
            else -> "No LAN response from $cleanIp:$port after $probeCount attempts. Verify the TV is powered on the same Wi-Fi network."
        }

        ConnectionTestResult(
            ok = portOpen,
            reachable = portOpen,
            hostReachable = hostReachable,
            portOpen = portOpen,
            ip = cleanIp,
            port = port,
            attempts = probeCount,
            received = responded.size,
            packetLossPct = lossPct,
            minMs = minMs,
            avgMs = avgMs,
            maxMs = maxMs,
            samples = samples,
            diagnostic = diagnostic
        )
    }

    suspend fun probeTvInfo(
        ip: String,
        port: Int,
        protocol: TVProtocol
    ): TvProbeResult = withContext(Dispatchers.IO) {
        val cleanIp = ip.trim()
        if (!isPrivateLanIpv4(cleanIp) || port !in allowedPorts) {
            return@withContext TvProbeResult(
                ok = false,
                reachable = false,
                message = "Provide a valid local Wi-Fi IPv4 address (192.168.x.x, 10.x.x.x, or 172.16-31.x.x) and supported TV port."
            )
        }

        if (protocol == TVProtocol.VIZIO_SMARTCAST || port in vizioPorts) {
            var conn: HttpsURLConnection? = null
            try {
                conn = openVizioLanConnection(cleanIp, port, "/state/device/power_mode", "GET", timeoutMs = 1800)
                if (conn != null && conn.responseCode > 0) {
                    return@withContext TvProbeResult(
                        ok = true,
                        reachable = true,
                        isOnn = true,
                        modelName = "55S4V1 / W4K55M-1030 (Vizio OS SmartCast)",
                        friendlyName = "Onn. Powered by VIZIO TV"
                    )
                }
            } catch (_: Exception) {
                // fall through
            } finally {
                conn?.disconnect()
            }
            return@withContext TvProbeResult(
                ok = false,
                reachable = false,
                message = "Vizio SmartCast port $port did not respond. Ensure TV is on the same Wi-Fi and Quick Start is enabled."
            )
        }

        var httpConn: HttpURLConnection? = null
        try {
            val url = URL("http://$cleanIp:$port/query/device-info")
            httpConn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 1600
                readTimeout = 1600
            }
            val code = httpConn.responseCode
            val body = (if (code in 200..299) httpConn.inputStream else httpConn.errorStream)
                ?.bufferedReader()?.readText().orEmpty()
            val modelMatch = Regex("<model-name>([^<]+)</model-name>", RegexOption.IGNORE_CASE).find(body)
            val friendlyMatch = Regex("<friendly-device-name>([^<]+)</friendly-device-name>", RegexOption.IGNORE_CASE).find(body)
            val isOnn = body.contains("onn", ignoreCase = true)
            TvProbeResult(
                ok = code in 200..299,
                reachable = true,
                isOnn = isOnn,
                modelName = modelMatch?.groupValues?.get(1),
                friendlyName = friendlyMatch?.groupValues?.get(1)
            )
        } catch (_: Exception) {
            TvProbeResult(
                ok = false,
                reachable = false,
                message = "TV did not respond on local Wi-Fi. You can still pair as a Wi-Fi target or enable Sandbox Mode."
            )
        } finally {
            httpConn?.disconnect()
        }
    }

    suspend fun startVizioPairing(ip: String, port: Int = 7345): VizioPairingChallenge =
        withContext(Dispatchers.IO) {
            if (!isPrivateLanIpv4(ip)) {
                return@withContext VizioPairingChallenge(
                    ok = false,
                    error = "Enter a local Wi-Fi IP address (e.g. 192.168.1.50)."
                )
            }
            var conn: HttpsURLConnection? = null
            try {
                val deviceId = "omnicast_android_55s4v1"
                conn = openVizioLanConnection(ip, port, "/pairing/start", "PUT", timeoutMs = 2500)
                    ?: return@withContext VizioPairingChallenge(ok = false, error = "Invalid SmartCast port.")
                val payload = JSONObject().apply {
                    put("DEVICE_ID", deviceId)
                    put("DEVICE_NAME", "OmniCast Remote")
                }
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.readText().orEmpty()
                val json = JSONObject(raw)
                val item = json.optJSONObject("ITEM")
                val reqToken = item?.optLong("PAIRING_REQ_TOKEN", -1L) ?: -1L
                val challengeType = item?.optInt("CHALLENGE_TYPE", 1) ?: 1
                if (code in 200..299 && reqToken >= 0L) {
                    VizioPairingChallenge(
                        ok = true,
                        deviceId = deviceId,
                        pairingReqToken = reqToken,
                        challengeType = challengeType
                    )
                } else {
                    VizioPairingChallenge(
                        ok = false,
                        error = "TV rejected pairing start (HTTP $code). Verify TV is awake on Wi-Fi."
                    )
                }
            } catch (_: Exception) {
                VizioPairingChallenge(
                    ok = false,
                    error = "Could not reach Onn. 55S4V1 at $ip:$port. Ensure phone and TV share the same Wi-Fi."
                )
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun completeVizioPairing(
        ip: String,
        port: Int = 7345,
        deviceId: String,
        pairingReqToken: Long,
        challengeType: Int,
        pin: String
    ): VizioPairingResult = withContext(Dispatchers.IO) {
        val cleanPin = pin.trim()
        if (!cleanPin.matches(Regex("^\\d{4}$"))) {
            return@withContext VizioPairingResult(ok = false, error = "Enter the 4-digit PIN shown on your TV.")
        }
        var conn: HttpsURLConnection? = null
        try {
            conn = openVizioLanConnection(ip, port, "/pairing/pair", "PUT", timeoutMs = 2500)
                ?: return@withContext VizioPairingResult(ok = false, error = "Invalid local TV address.")
            val payload = JSONObject().apply {
                put("DEVICE_ID", deviceId)
                put("CHALLENGE_TYPE", if (challengeType == 2) 2 else 1)
                put("RESPONSE_VALUE", cleanPin)
                put("PAIRING_REQ_TOKEN", pairingReqToken)
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.readText().orEmpty()
            val json = JSONObject(raw)
            val authToken = json.optJSONObject("ITEM")?.optString("AUTH_TOKEN").orEmpty()
            if (code in 200..299 && authToken.isNotBlank()) {
                VizioPairingResult(ok = true, authToken = authToken)
            } else {
                VizioPairingResult(ok = false, error = "PIN did not match or timed out. Request a new PIN.")
            }
        } catch (_: Exception) {
            VizioPairingResult(ok = false, error = "Pairing request failed over Wi-Fi.")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun discoverLocalTvs(context: Context, timeoutMs: Long = 2000L): List<DiscoveredLanTv> =
        withContext(Dispatchers.IO) {
            val found = ConcurrentHashMap<String, DiscoveredLanTv>()

            val nsdManager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager
            var discoveryListener: NsdManager.DiscoveryListener? = null
            if (nsdManager != null) {
                discoveryListener = object : NsdManager.DiscoveryListener {
                    override fun onDiscoveryStarted(regType: String) = Unit
                    override fun onServiceFound(service: NsdServiceInfo) {
                        try {
                            @Suppress("DEPRECATION")
                            nsdManager.resolveService(
                                service,
                                object : NsdManager.ResolveListener {
                                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                                        @Suppress("DEPRECATION")
                                        val host = resolved.host?.hostAddress ?: return
                                        if (!isPrivateLanIpv4(host)) return
                                        val resolvedPort = if (resolved.port in vizioPorts) resolved.port else 7345
                                        found["$host:$resolvedPort"] = DiscoveredLanTv(
                                            ip = host,
                                            port = resolvedPort,
                                            server = resolved.serviceName.ifBlank { "Onn. Powered by VIZIO ($host)" },
                                            protocol = TVProtocol.VIZIO_SMARTCAST
                                        )
                                    }
                                }
                            )
                        } catch (_: Exception) {
                        }
                    }

                    override fun onServiceLost(service: NsdServiceInfo) = Unit
                    override fun onDiscoveryStopped(serviceType: String) = Unit
                    override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
                    override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
                }
                try {
                    nsdManager.discoverServices("_viziocast._tcp.", NsdManager.PROTOCOL_DNS_SD, discoveryListener)
                } catch (_: Exception) {
                    discoveryListener = null
                }
            }

            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket().apply {
                    soTimeout = 900
                    broadcast = true
                }
                val queries = listOf(
                    "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 1\r\nST: roku:ecp\r\n\r\n",
                    "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 1\r\nST: urn:dial-multiscreen-org:service:dial:1\r\n\r\n"
                )
                val targetAddr = InetAddress.getByName("239.255.255.250")
                for (q in queries) {
                    val bytes = q.toByteArray()
                    socket.send(DatagramPacket(bytes, bytes.size, targetAddr, 1900))
                }

                val buffer = ByteArray(2048)
                val endAt = System.currentTimeMillis() + timeoutMs
                while (System.currentTimeMillis() < endAt) {
                    val response = DatagramPacket(buffer, buffer.size)
                    socket.receive(response)
                    val ip = response.address.hostAddress ?: continue
                    if (!isPrivateLanIpv4(ip)) continue
                    val payload = String(response.data, 0, response.length)
                    val isVizio = payload.contains("vizio", ignoreCase = true) ||
                        payload.contains("smartcast", ignoreCase = true)
                    val isRoku = payload.contains("roku", ignoreCase = true)
                    val port = if (isVizio) 7345 else 8060
                    val key = "$ip:$port"
                    if (!found.containsKey(key)) {
                        found[key] = DiscoveredLanTv(
                            ip = ip,
                            port = port,
                            server = when {
                                isVizio -> "Onn. Powered by VIZIO SmartCast"
                                isRoku -> "Onn. / Roku ECP Smart TV"
                                else -> "Smart TV UPnP"
                            },
                            protocol = when {
                                isVizio -> TVProtocol.VIZIO_SMARTCAST
                                isRoku -> TVProtocol.ROKU_ECP
                                else -> TVProtocol.GOOGLE_TV
                            }
                        )
                    }
                }
            } catch (_: Exception) {
            } finally {
                socket?.close()
            }

            if (discoveryListener != null && nsdManager != null) {
                delay(250)
                try {
                    nsdManager.stopServiceDiscovery(discoveryListener)
                } catch (_: Exception) {
                }
            }

            found.values.toList()
        }

    suspend fun sendCommand(
        ip: String,
        port: Int,
        protocol: TVProtocol,
        payload: ResolvedCommandPayload,
        authToken: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isPrivateLanIpv4(ip)) return@withContext false

        if (protocol == TVProtocol.VIZIO_SMARTCAST || port in vizioPorts) {
            var conn: HttpsURLConnection? = null
            try {
                val appSpec = payload.vizioAppConfig
                if (appSpec != null) {
                    conn = openVizioLanConnection(ip, port, "/app/launch", "PUT", authToken, timeoutMs = 1400)
                        ?: return@withContext false
                    val body = JSONObject().apply {
                        put(
                            "VALUE",
                            JSONObject().apply {
                                put("NAME_SPACE", appSpec.nameSpace)
                                put("APP_ID", appSpec.appId)
                                put("MESSAGE", JSONObject.NULL)
                            }
                        )
                    }
                    conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    return@withContext conn.responseCode in 200..299
                }

                val keyPair = payload.vizioKey ?: return@withContext false
                conn = openVizioLanConnection(ip, port, "/key_command/", "PUT", authToken, timeoutMs = 1400)
                    ?: return@withContext false
                val keyObj = JSONObject().apply {
                    put("CODESET", keyPair.codeset)
                    put("CODE", keyPair.code)
                    put("ACTION", "KEYPRESS")
                }
                val body = JSONObject().apply {
                    put("KEYLIST", JSONArray().put(keyObj))
                }
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                return@withContext conn.responseCode in 200..299
            } catch (_: Exception) {
                return@withContext false
            } finally {
                conn?.disconnect()
            }
        }

        // Roku ECP / IR bridge HTTP dispatch
        var connection: HttpURLConnection? = null
        try {
            val path = if (payload.ecpKey.startsWith("launch/")) {
                payload.ecpKey
            } else {
                "keypress/${payload.ecpKey}"
            }
            val url = URL("http://${ip.trim()}:$port/$path")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 1200
                readTimeout = 1200
                doOutput = false
            }
            connection.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun sendText(
        ip: String,
        port: Int,
        text: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isPrivateLanIpv4(ip)) return@withContext false
        var anyOk = false
        for (ch in text.take(40)) {
            var connection: HttpURLConnection? = null
            try {
                val encoded = URLEncoder.encode(ch.toString(), "UTF-8").replace("+", "%20")
                val url = URL("http://${ip.trim()}:$port/keypress/Lit_$encoded")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 900
                    readTimeout = 900
                }
                if (connection.responseCode in 200..299) {
                    anyOk = true
                }
            } catch (_: Exception) {
            } finally {
                connection?.disconnect()
            }
        }
        anyOk
    }
}
