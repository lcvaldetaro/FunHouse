package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.net.NetJson
import com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class NetworkMessageCompatTest {

    @Test
    fun testHostInfoRequestAndHostInfoRoundTrip() {
        val reqEncoded = Json.encodeToString<NetworkMessage>(NetworkMessage.HostInfoRequest)
        val reqType = Json.parseToJsonElement(reqEncoded).jsonObject["type"]?.jsonPrimitive?.content
        assertEquals(
            "com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.HostInfoRequest",
            reqType
        )
        val reqDecoded = NetJson.decodeFromString<NetworkMessage>(reqEncoded)
        assertEquals(NetworkMessage.HostInfoRequest, reqDecoded)

        val info = NetworkMessage.HostInfo(
            protocolVersion = 1,
            hostId = "0123456789abcdef",
            gameNickName = "funhouse",
            gameTitle = "Fun House",
            hostHandle = "Tester",
            playerCount = 2
        )
        val infoEncoded = Json.encodeToString<NetworkMessage>(info)
        val infoType = Json.parseToJsonElement(infoEncoded).jsonObject["type"]?.jsonPrimitive?.content
        assertEquals(
            "com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.HostInfo",
            infoType
        )
        val infoDecoded = NetJson.decodeFromString<NetworkMessage>(infoEncoded)
        assertEquals(info, infoDecoded)
    }

    @Test
    fun testUnknownFieldIgnored() {
        val futureHostInfoJson = """
            {
              "type": "com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.HostInfo",
              "protocolVersion": 2,
              "hostId": "fedcba9876543210",
              "gameNickName": "island",
              "gameTitle": "Lost Island",
              "hostHandle": "Captain",
              "playerCount": 3,
              "maxPlayers": 8,
              "extraBanner": "Welcome"
            }
        """.trimIndent()

        val decoded = NetJson.decodeFromString<NetworkMessage>(futureHostInfoJson)
        val hostInfo = assertIs<NetworkMessage.HostInfo>(decoded)
        assertEquals(2, hostInfo.protocolVersion)
        assertEquals("fedcba9876543210", hostInfo.hostId)
        assertEquals("island", hostInfo.gameNickName)
        assertEquals("Lost Island", hostInfo.gameTitle)
        assertEquals("Captain", hostInfo.hostHandle)
        assertEquals(3, hostInfo.playerCount)
    }

    @Test
    fun testExistingMessagesDecodeFromLiteralWireJson() {
        val joinRequestLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.JoinRequest","nickname":"Tester","gender":"Clown","description":"Funny","gameNickName":"funhouse","playerHandle":"Tester","handleType":"Clown","handleDescription":"Funny"}"""
        val joinReq = assertIs<NetworkMessage.JoinRequest>(
            NetJson.decodeFromString<NetworkMessage>(joinRequestLiteral)
        )
        assertEquals("Tester", joinReq.playerHandle)
        assertEquals("funhouse", joinReq.gameNickName)
        assertEquals(joinReq, Json.decodeFromString<NetworkMessage>(joinRequestLiteral))

        val joinResponseLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.JoinResponse","success":true,"playerIndex":2,"gameTitle":"Fun House","gameDescription":"Escape if you can!","playerGoal":"Find the exit"}"""
        val joinResp = assertIs<NetworkMessage.JoinResponse>(
            NetJson.decodeFromString<NetworkMessage>(joinResponseLiteral)
        )
        assertTrue(joinResp.success)
        assertEquals(2, joinResp.playerIndex)
        assertEquals(joinResp, Json.decodeFromString<NetworkMessage>(joinResponseLiteral))

        val submitCommandLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.SubmitCommand","text":"look"}"""
        val submitCmd = assertIs<NetworkMessage.SubmitCommand>(
            NetJson.decodeFromString<NetworkMessage>(submitCommandLiteral)
        )
        assertEquals("look", submitCmd.text)
        assertEquals(submitCmd, Json.decodeFromString<NetworkMessage>(submitCommandLiteral))

        val terminalUpdateLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.TerminalUpdate","text":"You are in the lobby.\n"}"""
        val termUpdate = assertIs<NetworkMessage.TerminalUpdate>(
            NetJson.decodeFromString<NetworkMessage>(terminalUpdateLiteral)
        )
        assertEquals("You are in the lobby.\n", termUpdate.text)
        assertEquals(termUpdate, Json.decodeFromString<NetworkMessage>(terminalUpdateLiteral))

        val broadcastUpdateLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.BroadcastUpdate","text":"Guest has entered the room.\n"}"""
        val broadcastUpdate = assertIs<NetworkMessage.BroadcastUpdate>(
            NetJson.decodeFromString<NetworkMessage>(broadcastUpdateLiteral)
        )
        assertEquals("Guest has entered the room.\n", broadcastUpdate.text)
        assertEquals(broadcastUpdate, Json.decodeFromString<NetworkMessage>(broadcastUpdateLiteral))

        val pingLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.Ping"}"""
        val ping = NetJson.decodeFromString<NetworkMessage>(pingLiteral)
        assertEquals(NetworkMessage.Ping, ping)
        assertEquals(ping, Json.decodeFromString<NetworkMessage>(pingLiteral))
    }

    @Test
    fun testTerminalUpdateDefaultOmitsNullHandleFields() {
        val encoded = Json.encodeToString<NetworkMessage>(NetworkMessage.TerminalUpdate("Hello\n"))
        val obj = Json.parseToJsonElement(encoded).jsonObject
        kotlin.test.assertFalse(obj.containsKey("updatedHandle"))
        kotlin.test.assertFalse(obj.containsKey("updatedHandleType"))
        kotlin.test.assertFalse(obj.containsKey("updatedHandleDescription"))
    }

    @Test
    fun testTerminalUpdateWithUpdatedHandleRoundTripsAndDecodes() {
        val msg = NetworkMessage.TerminalUpdate(
            text = "Your name is now Maria.\n",
            updatedHandle = "Maria",
            updatedHandleType = "Pirate",
            updatedHandleDescription = "A swashbuckling buccaneer seeking plunder"
        )
        val encoded = Json.encodeToString<NetworkMessage>(msg)
        val decoded = assertIs<NetworkMessage.TerminalUpdate>(NetJson.decodeFromString<NetworkMessage>(encoded))
        assertEquals(msg.text, decoded.text)
        assertEquals(msg.updatedHandle, decoded.updatedHandle)
        assertEquals(msg.updatedHandleType, decoded.updatedHandleType)
        assertEquals(msg.updatedHandleDescription, decoded.updatedHandleDescription)
    }

    @Test
    fun testJoinRequestWithoutPlayerIdIsLegacyCompatible() {
        val encoded = Json.encodeToString<NetworkMessage>(
            NetworkMessage.JoinRequest(nickname = "Tester", gameNickName = "funhouse")
        )
        val obj = Json.parseToJsonElement(encoded).jsonObject
        kotlin.test.assertFalse(obj.containsKey("playerId"))

        val legacyLiteral =
            """{"type":"com.funhouse.feature.funhouseenginekotlin.net.NetworkMessage.JoinRequest","nickname":"Tester","gender":"Clown","description":"Funny","gameNickName":"funhouse","playerHandle":"Tester","handleType":"Clown","handleDescription":"Funny"}"""
        val decoded = assertIs<NetworkMessage.JoinRequest>(NetJson.decodeFromString<NetworkMessage>(legacyLiteral))
        assertEquals("", decoded.playerId)
    }

    @Test
    fun testJoinRequestWithPlayerIdRoundTrips() {
        val msg = NetworkMessage.JoinRequest(
            nickname = "Tester",
            gameNickName = "funhouse",
            playerId = "0123456789abcdef"
        )
        val encoded = Json.encodeToString<NetworkMessage>(msg)
        val decoded = assertIs<NetworkMessage.JoinRequest>(NetJson.decodeFromString<NetworkMessage>(encoded))
        assertEquals(msg, decoded)
    }
}
