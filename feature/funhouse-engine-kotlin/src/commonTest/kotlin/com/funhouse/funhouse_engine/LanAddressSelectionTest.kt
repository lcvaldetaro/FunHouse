package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress
import com.funhouse.feature.funhouseenginekotlin.net.isMobileWifiInterfaceCandidate
import com.funhouse.feature.funhouseenginekotlin.net.selectLanAddresses
import com.funhouse.shared.common.models.isValidJoinAddress
import com.funhouse.shared.common.models.isValidJoinPort
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LanAddressSelectionTest {

    @Test
    fun testMobileDataExcluded() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("rmnet0", "10.12.0.5"),
                InterfaceAddress("wlan0", "192.168.1.20")
            )
        )
        assertEquals(listOf("192.168.1.20"), result)
    }

    @Test
    fun testIosCellularExcluded() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("pdp_ip0", "10.40.1.2"),
                InterfaceAddress("en0", "192.168.0.7")
            )
        )
        assertEquals(listOf("192.168.0.7"), result)
    }

    @Test
    fun testOsWifiFlagWins() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("eth0", "192.168.1.50", osSaysWifiOrEthernet = false),
                InterfaceAddress("custom_iface0", "10.0.1.99", osSaysWifiOrEthernet = true)
            )
        )
        assertEquals(listOf("10.0.1.99", "192.168.1.50"), result)
    }

    @Test
    fun testLinkLocalAndLoopbackDropped() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("wlan0", "169.254.10.20"),
                InterfaceAddress("lo0", "127.0.0.1"),
                InterfaceAddress("en0", "192.0.0.4"),
                InterfaceAddress("en0", "0.0.0.0")
            )
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun testVirtualAdaptersDropped() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("docker0", "172.17.0.1"),
                InterfaceAddress("vmnet8", "192.168.100.1"),
                InterfaceAddress("utun3", "10.8.0.2"),
                InterfaceAddress("bridge100", "172.20.10.1"),
                InterfaceAddress("awdl0", "192.168.5.1")
            )
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun testWindowsVirtualDisplayNameExcluded() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress(
                    interfaceName = "eth2",
                    ipv4 = "172.24.16.1",
                    displayName = "Hyper-V Virtual Ethernet Adapter"
                ),
                InterfaceAddress(
                    interfaceName = "wlan0",
                    ipv4 = "10.0.0.15",
                    displayName = "Intel Wi-Fi"
                )
            )
        )
        assertEquals(listOf("10.0.0.15"), result)
    }

    @Test
    fun testAndroidHotspotKept() {
        val result = selectLanAddresses(
            listOf(
                InterfaceAddress("ap0", "192.168.43.1")
            )
        )
        assertEquals(listOf("192.168.43.1"), result)
    }

    @Test
    fun testEmptyInput() {
        assertTrue(selectLanAddresses(emptyList()).isEmpty())
    }

    @Test
    fun testManualAddressAndPortValidation() {
        assertTrue(isValidJoinAddress("192.168.1.20"))
        assertTrue(isValidJoinAddress("  10.0.2.2  "))
        assertTrue(isValidJoinAddress("macbook.local"))
        assertTrue(isValidJoinAddress("localhost"))

        assertFalse(isValidJoinAddress(""))
        assertFalse(isValidJoinAddress("   "))
        assertFalse(isValidJoinAddress("192.168.1.999"))
        assertFalse(isValidJoinAddress("192.168.1"))
        assertFalse(isValidJoinAddress("192.168.1.20:8082"))
        assertFalse(isValidJoinAddress("ws://192.168.1.20"))
        assertFalse(isValidJoinAddress("bad host"))
        assertFalse(isValidJoinAddress("-bad.local"))

        assertTrue(isValidJoinPort("8082"))
        assertTrue(isValidJoinPort("1"))
        assertTrue(isValidJoinPort("65535"))
        assertFalse(isValidJoinPort("0"))
        assertFalse(isValidJoinPort("65536"))
        assertFalse(isValidJoinPort("abc"))
    }

    @Test
    fun testMobileWifiCheckAndroidWifiOffCellularOn() {
        val candidates = listOf(
            InterfaceAddress("rmnet0", "10.12.0.5", osSaysWifiOrEthernet = false),
            InterfaceAddress("seth_lte0", "10.99.1.2", osSaysWifiOrEthernet = false),
            InterfaceAddress("oem_cell0", "10.99.2.3", osSaysWifiOrEthernet = false)
        )
        assertFalse(isMobileWifiInterfaceCandidate(candidates, hasAuthoritativeConnectivityManager = true))
    }

    @Test
    fun testMobileWifiCheckAndroidWifiConnected() {
        val candidates = listOf(
            InterfaceAddress("wlan0", "192.168.1.20", osSaysWifiOrEthernet = true)
        )
        assertTrue(isMobileWifiInterfaceCandidate(candidates, hasAuthoritativeConnectivityManager = true))
    }

    @Test
    fun testMobileWifiCheckAndroidHotspotAllowed() {
        val candidates = listOf(
            InterfaceAddress("ap0", "192.168.43.1", osSaysWifiOrEthernet = false)
        )
        assertTrue(isMobileWifiInterfaceCandidate(candidates, hasAuthoritativeConnectivityManager = true))
    }

    @Test
    fun testMobileWifiCheckIosCellularImsAndVpnExcluded() {
        val candidates = listOf(
            InterfaceAddress("pdp_ip0", "10.40.1.2"),
            InterfaceAddress("ipsec0", "10.50.0.8"),
            InterfaceAddress("epdg0", "10.60.0.4"),
            InterfaceAddress("ppp0", "10.70.0.2"),
            InterfaceAddress("utun2", "10.8.0.2"),
            InterfaceAddress("awdl0", "192.168.5.1")
        )
        assertFalse(isMobileWifiInterfaceCandidate(candidates, hasAuthoritativeConnectivityManager = false))
        assertEquals(emptyList(), selectLanAddresses(candidates))
    }

    @Test
    fun testMobileWifiCheckIosWifiConnectedAndLinkLocalRejected() {
        assertTrue(
            isMobileWifiInterfaceCandidate(
                listOf(InterfaceAddress("en0", "192.168.0.7")),
                hasAuthoritativeConnectivityManager = false
            )
        )
        assertFalse(
            isMobileWifiInterfaceCandidate(
                listOf(InterfaceAddress("en0", "169.254.12.34")),
                hasAuthoritativeConnectivityManager = false
            )
        )
    }
}
