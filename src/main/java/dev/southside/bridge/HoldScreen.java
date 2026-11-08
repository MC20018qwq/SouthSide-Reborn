package dev.southside.bridge;

import dev.southside.Southside;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Reconnection cover only; first login takes place before Minecraft is initialized. */
public final class HoldScreen extends Screen {
    public HoldScreen(){super(Text.literal("Southside 会话已暂停"));}
    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("打开登录窗口"),b->LaunchBridge.show()).dimensions(width/2-100,height/2,200,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("退出客户端"),b->client.scheduleStop()).dimensions(width/2-100,height/2+28,200,20).build());
    }
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta) {
        context.fill(0,0,width,height,0xff15181e);
        context.drawCenteredTextWithShadow(textRenderer,"请在 Southside 登录窗口中继续",width/2,height/2-42,0xffe8eef7);
        context.drawCenteredTextWithShadow(textRenderer,Southside.INSTANCE.entryMessage(),width/2,height/2-24,0xffa6b9cd);
        super.render(context,mouseX,mouseY,delta);
    }
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public void close(){}
}
