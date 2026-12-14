package com.example.data

import okhttp3.ConnectionPool
import okhttp3.Dns
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

/**
 * Network performance tuning optimized for dual-stack home Wi-Fi networks:
 * prioritizes IPv4 addresses first so broken/blackholed Wi-Fi IPv6 routes
 * never stall playlist downloads, thumbnails, or live HLS handshakes, while
 * preserving IPv6 addresses as automatic fallbacks.
 */
object VexoraNetworkTuning {

    val ipv4FirstDns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val resolved = Dns.SYSTEM.lookup(hostname)
            return orderAddressesIpv4First(resolved)
        }
    }

    internal fun orderAddressesIpv4First(addresses: List<InetAddress>): List<InetAddress> {
        if (addresses.size <= 1) return addresses
        val ipv4 = ArrayList<InetAddress>(addresses.size)
        val other = ArrayList<InetAddress>(addresses.size)
        for (addr in addresses) {
            if (addr is Inet4Address) {
                ipv4.add(addr)
            } else {
                other.add(addr)
            }
        }
        if (ipv4.isEmpty() || other.isEmpty()) return addresses
        ipv4.addAll(other)
        return ipv4
    }

    fun createWifiConnectionPool(maxIdle: Int = 10): ConnectionPool =
        ConnectionPool(maxIdle, 90L, TimeUnit.SECONDS)
}
