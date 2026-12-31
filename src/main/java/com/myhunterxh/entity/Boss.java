package com.myhunterxh.entity;

import org.jetbrains.annotations.Nullable;

/**
 * Quien ahora mismo pelea como jefe. A un jefe no se le domina ni se le corta el Nen, lo que lo clava le dura menos y siempre sabe quién le pega.
 */
public interface Boss {

    boolean isBoss();

    static boolean is(@Nullable Object who) { return who instanceof Boss b && b.isBoss(); }
}
