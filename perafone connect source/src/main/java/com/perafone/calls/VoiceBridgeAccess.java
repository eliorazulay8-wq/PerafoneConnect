package com.perafone.calls;

import java.lang.reflect.Method;
import java.util.UUID;

/** Calls the optional Simple Voice Chat bridge without loading its API when absent. */
final class VoiceBridgeAccess {
    private VoiceBridgeAccess() { }

    static boolean connect(UUID first, UUID second) {
        try {
            Class<?> bridge = Class.forName("com.perafone.calls.VoiceBridge");
            Method connect = bridge.getMethod("connect", UUID.class, UUID.class);
            return Boolean.TRUE.equals(connect.invoke(null, first, second));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    static void disconnect(UUID first, UUID second) {
        try {
            Class<?> bridge = Class.forName("com.perafone.calls.VoiceBridge");
            Method disconnect = bridge.getMethod("disconnect", UUID.class, UUID.class);
            disconnect.invoke(null, first, second);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // The optional voice integration is not installed.
        }
    }
}
