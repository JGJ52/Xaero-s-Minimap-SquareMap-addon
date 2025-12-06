package hu.jgj52.xaerosminimapsquaremapaddon.client;

import io.wispforest.owo.config.annotation.Config;
import io.wispforest.owo.config.annotation.Modmenu;

@Modmenu(modId = "xaerosminimapsquaremapaddon")
@Config(name = "config", wrapperName = "Config")
public class ConfigModel {
    public String serverIP = "hypixel.net";
    public String squareMapURL = "https://minemania.hu/maps/szabad";
}
