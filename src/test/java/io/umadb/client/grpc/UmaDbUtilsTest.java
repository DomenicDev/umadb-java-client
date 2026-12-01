package io.umadb.client.grpc;

import io.umadb.client.ReadRequest;
import io.umadb.client.ServerInfo;
import org.junit.jupiter.api.Test;
import umadb.v1.Umadb;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the mapping between client types and their protobuf counterparts.
 */
class UmaDbUtilsTest {

    @Test
    void readRequestAfterIsSentAsAfter() {
        var proto = UmaDbUtils.toUmadbReadRequest(ReadRequest.builder().after(42L).build());

        assertTrue(proto.hasAfter());
        assertEquals(42L, proto.getAfter());
        assertFalse(proto.hasStart());
    }

    @Test
    @SuppressWarnings("deprecation")
    void readRequestStartIsStillSentAsStart() {
        var proto = UmaDbUtils.toUmadbReadRequest(ReadRequest.all().withStart(7L));

        assertTrue(proto.hasStart());
        assertEquals(7L, proto.getStart());
        assertFalse(proto.hasAfter());
    }

    @Test
    void readRequestWithoutPositionSendsNeither() {
        var proto = UmaDbUtils.toUmadbReadRequest(ReadRequest.all());

        assertFalse(proto.hasStart());
        assertFalse(proto.hasAfter());
    }

    @Test
    void serverInfoResponseIsMapped() {
        var response = Umadb.ServerInfoResponse.newBuilder()
                .setVersion("0.8.1")
                .setProtocolVersion(2)
                .build();

        assertEquals(new ServerInfo("0.8.1", 2), UmaDbUtils.toServerInfo(response));
    }
}
