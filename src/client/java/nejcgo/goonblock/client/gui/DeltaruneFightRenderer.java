package nejcgo.goonblock.client.gui;

import nejcgo.goonblock.util.ObjModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public class DeltaruneFightRenderer extends Screen {
    private ObjModel playerModel;

    public DeltaruneFightRenderer() {
        super(Component.literal("Deltarune Combat"));
    }

    @Override
    protected void init() {
        super.init();
        if (playerModel == null) {
            try {
                Identifier id = Identifier.fromNamespaceAndPath("goonblock", "models/goonBlockDeltarune.obj");
                var res = Minecraft.getInstance().getResourceManager().getResource(id).orElseThrow();
                try (var in = res.open()) {
                    playerModel = ObjModel.load(in);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (playerModel == null) return;

        // get player skin
        Identifier skin = Identifier.fromNamespaceAndPath("minecraft", "textures/entity/player/wide/steve.png");
        var player = Minecraft.getInstance().player;
        if (player != null) {
            try {
                skin = player.getSkin().body().texturePath();
            } catch (Exception ignored) {}
        }
        final Identifier tex = skin;

        int x = this.width / 4;
        int y = this.height / 2 + 30;
        float scale = 4.0f;

        Matrix4f mat = new Matrix4f().identity()
                .translate(x, y, 150.0f)
                .scale(scale, -scale, scale)
                .rotateY((float) Math.toRadians(-135))
                .translate(1.5f, -14.0f, 0.0f);

        var texObj = Minecraft.getInstance().getTextureManager().getTexture(tex);
        var view = texObj.getTextureView();
        var sampler = texObj.getSampler();
        var setup = net.minecraft.client.gui.render.TextureSetup.singleTexture(view, sampler);
        var scissor = graphics.scissorStack.peek();
        var bounds = new net.minecraft.client.gui.navigation.ScreenRectangle(x - 60, y - 80, 120, 160);

        graphics.guiRenderState.addGuiElement(new net.minecraft.client.renderer.state.gui.GuiElementRenderState() {
            @Override
            public void buildVertices(com.mojang.blaze3d.vertex.VertexConsumer buf) {
                playerModel.render(mat, buf, 0xF000F0, 0, 0xFFFFFFFF);
            }
            @Override public com.mojang.blaze3d.pipeline.RenderPipeline pipeline() { return RenderPipelines.ENTITY_CUTOUT; }
            @Override public net.minecraft.client.gui.render.TextureSetup textureSetup() { return setup; }
            @Override public net.minecraft.client.gui.navigation.ScreenRectangle scissorArea() { return scissor; }
            @Override public net.minecraft.client.gui.navigation.ScreenRectangle bounds() { return bounds; }
        });
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreenAndShow(null);
    }
}
