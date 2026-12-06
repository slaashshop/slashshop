package dev.slashshop.hud;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Clicks-per-second counter, polled each tick (no mixins needed). */
public final class Cps {
    private Cps() {}
    private static final Deque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    public static boolean leftDown, rightDown;

    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        long win = mc.getWindow().handle();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS && mc.screen == null;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS && mc.screen == null;
        if (l && !leftDown) left.add(now);
        if (r && !rightDown) right.add(now);
        leftDown = l; rightDown = r;
        prune(left, now); prune(right, now);
    }

    private static void prune(Deque<Long> q, long now) { while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst(); }
    public static int left() { return left.size(); }
    public static int right() { return right.size(); }
}
