package io.github.rs0325.mcicon.helper.macos;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MemoryTest {
    @Test void VM容量は単独の要求と搭載メモリから二GiBを引いた容量で比較する() throws Exception {
        assertEquals(3072,MacRuntime.desiredMemory(1024));assertEquals(7168,MacRuntime.desiredMemory(3072));
        assertEquals(22528,MacRuntime.memoryCapacityMiB(24L*1024*1024*1024));
        assertDoesNotThrow(()->MacRuntime.requireMemory(7168,MacRuntime.memoryCapacityMiB(24L*1024*1024*1024)));
        assertDoesNotThrow(()->MacRuntime.requireMemory(7168,MacRuntime.memoryCapacityMiB(9L*1024*1024*1024)));
        var failure=assertThrows(IOException.class,()->MacRuntime.requireMemory(7168,MacRuntime.memoryCapacityMiB(8L*1024*1024*1024)));
        assertTrue(failure.getMessage().contains("要求 7168 MiB"));assertTrue(failure.getMessage().contains("容量 6144 MiB"));assertTrue(failure.getMessage().contains("要求メモリを減らして再生成"));
        assertThrows(IOException.class,()->MacRuntime.requireMemory(22529,MacRuntime.memoryCapacityMiB(24L*1024*1024*1024)));
    }
    @Test void container一覧は完全IDを受け取り空の一覧を許す() throws Exception {
        assertEquals(List.of(),DockerTransport.ids(new byte[0]));assertEquals(List.of("a".repeat(64)),DockerTransport.ids(("a".repeat(64)+"\n").getBytes(StandardCharsets.US_ASCII)));
        assertThrows(IOException.class,()->DockerTransport.ids("short-id".getBytes(StandardCharsets.US_ASCII)));
    }
    @Test void 失敗したclient操作はstderrの末尾を原因として示す() throws Exception {
        assertDoesNotThrow(()->MacRuntime.requireZero(new Commands.Result(0,new byte[0],"warning".getBytes(StandardCharsets.UTF_8)),"guest owner照合"));
        var failure=assertThrows(IOException.class,()->MacRuntime.requireZero(new Commands.Result(255,new byte[0],("head\n"+"x".repeat(500)+"\nssh: connect refused\n").getBytes(StandardCharsets.UTF_8)),"guest owner照合"));
        assertTrue(failure.getMessage().startsWith("guest owner照合が失敗しました（exit 255、stderr: …"),failure.getMessage());
        assertTrue(failure.getMessage().contains("x ssh: connect refused）"),failure.getMessage());assertFalse(failure.getMessage().contains("head"));
        var silent=assertThrows(IOException.class,()->MacRuntime.requireZero(new Commands.Result(126,new byte[0],new byte[0]),"guest owner照合"));
        assertTrue(silent.getMessage().startsWith("guest owner照合が失敗しました（exit 126）"),silent.getMessage());
    }
}
