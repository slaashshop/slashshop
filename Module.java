package dev.slashshop.config;

import dev.slashshop.hud.Panel;
import java.util.ArrayList;
import java.util.List;

public final class Module {
    public final String name, desc;
    public final Category category;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();
    public Panel panel; // optional HUD panel

    // GUI animation state
    public float anim, expandAnim;
    public boolean expanded;

    public Module(String name, String desc, Category category, boolean enabled) {
        this.name = name; this.desc = desc; this.category = category; this.enabled = enabled;
        this.anim = enabled ? 1f : 0f;
    }

    public <S extends Setting> S add(S s) { settings.add(s); return s; }
    public Module panel(Panel p) { this.panel = p; return this; }
    public String key() { return name.toLowerCase().replace(' ', '_'); }
}
