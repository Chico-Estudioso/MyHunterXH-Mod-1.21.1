package com.myhunterxh.boss.fight;

/**
 * Un gesto de un jefe: el de su cuerpo y el que más se le parece en el de todos. Vacío: ese cuerpo no hace nada. Los suyos los crea su kit con {@link BossKit#gesture}, y así
 * {@code BodyTests} sabe cuáles puede pedir y falla si su modelo no los tiene, o si tiene uno que nadie pide.
 */
public record Gesture(String own, String common) {}
