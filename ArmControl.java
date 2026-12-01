package com.armcontrol;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public final class ArmControl {
    public static final class State {
        public boolean target;
        public float out, prevOut, x, y, prevX, prevY;

        void step() {
            prevOut = out;
            prevX = x;
            prevY = y;
            float t = target ? 1f : 0f;
            out += (t - out) * 0.25f;
            if (Math.abs(t - out) < 0.01f) out = t;
        }

        public boolean visible() { return target || out > 0.001f; }

        public float outAt(float pt) {
            float o = MathHelper.lerp(pt, prevOut, out);
            return o * o * (3f - 2f * o);
        }

        public float xAt(float pt) { return MathHelper.lerp(pt, prevX, x); }

        public float yAt(float pt) { return MathHelper.lerp(pt, prevY, y); }
    }

    public static final State LEFT = new State();
    public static final State RIGHT = new State();

    /** 0 = ничего, 1 = левая рука, 2 = правая рука */
    public static int selected = 0;

    private static final float SPEED = 0.04f;
    private static int savedSlot;
    private static boolean wasL, wasR, was1, was2;

    public static State of(Arm arm) {
        return arm == Arm.LEFT ? LEFT : RIGHT;
    }

    public static void saveSlot(MinecraftClient mc) {
        if (mc.player != null) savedSlot = mc.player.getInventory().selectedSlot;
    }

    public static void tick(MinecraftClient mc) {
        LEFT.step();
        RIGHT.step();
        if (mc.player == null) return;

        long w = mc.getWindow().getHandle();
        boolean kl = down(w, GLFW.GLFW_KEY_LEFT), kr = down(w, GLFW.GLFW_KEY_RIGHT);
        boolean ku = down(w, GLFW.GLFW_KEY_UP), kd = down(w, GLFW.GLFW_KEY_DOWN);
        boolean k1 = down(w, GLFW.GLFW_KEY_1), k2 = down(w, GLFW.GLFW_KEY_2);

        if (mc.currentScreen == null) {
            boolean anyOut = LEFT.target || RIGHT.target;
            if (k1 && !was1 && (anyOut || selected != 0)) select(mc, 1);
            if (k2 && !was2 && (anyOut || selected != 0)) select(mc, 2);

            State s = selected == 1 ? LEFT : selected == 2 ? RIGHT : null;
            if (s == null) {
                if (kl && !wasL) LEFT.target = !LEFT.target;
                if (kr && !wasR) RIGHT.target = !RIGHT.target;
            } else {
                if (kl) s.x -= SPEED;
                if (kr) s.x += SPEED;
                if (ku) s.y += SPEED;
                if (kd) s.y -= SPEED;
                s.x = MathHelper.clamp(s.x, -1f, 1f);
                s.y = MathHelper.clamp(s.y, -1f, 1f);
            }
        }
        wasL = kl;
        wasR = kr;
        was1 = k1;
        was2 = k2;
    }

    private static void select(MinecraftClient mc, int n) {
        if (selected == n) {
            selected = 0;
            mc.player.sendMessage(Text.literal("Рука отпущена"), true);
        } else {
            selected = n;
            (n == 1 ? LEFT : RIGHT).target = true;
            mc.player.sendMessage(Text.literal(n == 1 ? "Выбрана левая рука: двигай стрелками"
                    : "Выбрана правая рука: двигай стрелками"), true);
        }
        // клавиши 1 и 2 в это время переключили бы слот хотбара: возвращаем его обратно
        mc.player.getInventory().selectedSlot = savedSlot;
    }

    private static boolean down(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }
}
