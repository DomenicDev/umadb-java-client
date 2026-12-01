package io.umadb.client;

/**
 * Describes the UmaDB server a client is connected to.
 * <p>
 * Returned by {@link UmaDbClient#getServerInfo()} and
 * {@link UmaDbAsyncClient#getServerInfo()}. Requires UmaDB 0.8.1 or newer.
 *
 * @param version         the server's release version, for example {@code "0.8.1"}
 * @param protocolVersion the wire protocol version within {@code umadb.v1}; increases
 *                        monotonically as the protocol gains features
 *                        ({@code 1} = UmaDB 0.7.x, {@code 2} = UmaDB 0.8.1)
 */
public record ServerInfo(
        String version,
        int protocolVersion
) {
}
