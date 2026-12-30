package com.denis535.game_engine_pro.content.scene

public class Scene {
    public val Name: String?
    public val Roots: List<Node>

    public constructor(name: String?, roots: List<Node>) {
        this.Name = name
        this.Roots = roots
    }

}
