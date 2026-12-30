package com.myhunterxh.client.render;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Si hay un paquete de sombras puesto. Se le pregunta a Iris sin depender de él: puede no estar instalado. */
public final class ShaderPacks {

    private static final BooleanSupplier ASK = find();

    private ShaderPacks() {}

    public static boolean inUse() { return ASK.getAsBoolean(); }

    private static BooleanSupplier find() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            Method inUse = api.getMethod("isShaderPackInUse");
            return () -> {
                try {
                    return (boolean) inUse.invoke(iris);
                } catch (ReflectiveOperationException e) {
                    return false;
                }
            };
        } catch (ReflectiveOperationException | LinkageError e) {
            return () -> false;
        }
    }
}
