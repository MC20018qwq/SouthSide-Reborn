package dev.southside.module.impl.movement;

import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;

/**
 * Exploits GrimAC commit 77d07fb44 "patch sideways sprint" vulnerability
 *
 * 漏洞原理:
 * - GrimAC PredictionEngine.java:742:
 *   if (knownInput.forward() || player.isSprinting && !player.isSwimming)
 * - 当 isSprinting=true 时,即使没按 W 键,服务端也强制认为有 forward 输入
 * - 服务端预测: forward + strafe (对角线移动)
 * - 客户端实际: pure strafe (单轴移动)
 * - 速度计算错误,可达 7.5 BPS
 *
 * 使用方法:
 * 1. 开启模块
 * 2. 按住 Ctrl (sprint)
 * 3. 只按 A 或 D,不要按 W
 * 4. 用鼠标调整视角朝你想去的方向
 * 5. 你会以 7.5 BPS 的速度侧向飞奔
 */
public class GrimSpeed extends Module {

    public GrimSpeed() {
        super(Category.Movement,"GrimSpeed", "7.5 BPS sideways sprint");
    }

    @EventHandler
    public void onMotion(MotionEvent event) {
        if (event.getPhase() != Stage.PRE) return;
        if (mc.player == null || mc.world == null) return;

        // 核心漏洞利用:保持 sprint = true
        // 然后只按 strafe 键 (A/D),不按 forward (W)
        // 服务端会因为 isSprinting=true 而强制添加 forward 输入
        // 但客户端实际只在 strafe

        // 强制开启 sprint
        mc.player.setSprinting(true);

        // 玩家只需要按 A 或 D,不按 W
        // 模块会自动处理其余部分
        // 漏洞在服务端预测逻辑,客户端不需要做任何欺骗
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.setSprinting(false);
        }
        super.onDisable();
    }
}
