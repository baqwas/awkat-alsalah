package com.parkcircus.prayerapp.core

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object NtpTimeClient {
    private const val TAG = "NtpTimeClient"
    private val HOSTS = listOf("pool.ntp.org", "time.google.com", "time.windows.com")

    suspend fun syncOffset(): Long? = withContext(Dispatchers.IO) {
        for (host in HOSTS) {
            try {
                val address = InetAddress.getByName(host)
                val socket = DatagramSocket().apply { soTimeout = 3000 }
                val buffer = ByteArray(48).apply { this[0] = 0x1B }

                val requestPacket = DatagramPacket(buffer, buffer.size, address, 123)
                val t0 = System.currentTimeMillis()
                socket.send(requestPacket)

                val responsePacket = DatagramPacket(buffer, buffer.size)
                socket.receive(responsePacket)
                val t3 = System.currentTimeMillis()

                val t1 = readTimestamp(buffer, 32)
                val t2 = readTimestamp(buffer, 40)
                socket.close()

                val offset = ((t1 - t0) + (t2 - t3)) / 2
                Log.d(TAG, "Successfully synced with $host. Offset: ${offset}ms")
                return@withContext offset
            } catch (e: Exception) {
                Log.w(TAG, "Failed syncing with $host: ${e.message}")
            }
        }
        null
    }

    private fun readTimestamp(buffer: ByteArray, offset: Int): Long {
        var seconds = 0L
        for (i in 0..3) {
            seconds = (seconds shl 8) or (buffer[offset + i].toLong() and 0xFFL)
        }
        var fraction = 0L
        for (i in 4..7) {
            fraction = (fraction shl 8) or (buffer[offset + i].toLong() and 0xFFL)
        }
        return (seconds - 2208988800L) * 1000 + (fraction * 1000) / 0x100000000L
    }
}