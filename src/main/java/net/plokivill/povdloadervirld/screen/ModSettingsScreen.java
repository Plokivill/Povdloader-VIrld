package net.plokivill.povdloadervirld.screen;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.config.ModConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
@Environment(EnvType.CLIENT)
public class ModSettingsScreen extends Screen {
   private final Screen parent;
   private Category currentCategory = Category.GENERAL;
   private Button generalButton, exportButton, autoExportServerButton, autoExportSingleplayerButton;
   private Button autoStartServerButton, autoStartSingleplayerButton, exportWithTexturePackButton, saveContainersButton;
   public ModSettingsScreen(Screen parent) { super(Component.translatable("povdloadervirld.config.title")); this.parent = parent; }
   @Override
   protected void init() {
      super.init();
      int leftW = 150, leftX = 20, rightX = leftX + leftW + 20, rightW = this.width - rightX - 20, h = 20, sp = 8, y0 = 30;
      this.generalButton = Button.builder(Component.translatable("povdloadervirld.config.category.general"), b -> switchCat(Category.GENERAL)).bounds(leftX, y0, leftW, h).build();
      this.exportButton = Button.builder(Component.translatable("povdloadervirld.config.category.export"), b -> switchCat(Category.EXPORT)).bounds(leftX, y0 + h + sp, leftW, h).build();
      this.addRenderableWidget(this.generalButton); this.addRenderableWidget(this.exportButton);
      var cfg = ModConfig.getInstance();
      this.autoExportServerButton = Button.builder(getToggleText("povdloadervirld.config.autoExportServer", cfg.isAutoExportServer()), b -> { cfg.setAutoExportServer(!cfg.isAutoExportServer()); b.setMessage(getToggleText("povdloadervirld.config.autoExportServer", cfg.isAutoExportServer())); }).bounds(rightX, y0, rightW, h).build();
      this.autoExportSingleplayerButton = Button.builder(getToggleText("povdloadervirld.config.autoExportSingleplayer", cfg.isAutoExportSingleplayer()), b -> { cfg.setAutoExportSingleplayer(!cfg.isAutoExportSingleplayer()); b.setMessage(getToggleText("povdloadervirld.config.autoExportSingleplayer", cfg.isAutoExportSingleplayer())); }).bounds(rightX, y0 + (h + sp), rightW, h).build();
      this.autoStartServerButton = Button.builder(getToggleText("povdloadervirld.config.autoStartServer", cfg.isAutoStartServer()), b -> { cfg.setAutoStartServer(!cfg.isAutoStartServer()); b.setMessage(getToggleText("povdloadervirld.config.autoStartServer", cfg.isAutoStartServer())); }).bounds(rightX, y0 + (h + sp) * 2, rightW, h).build();
      this.autoStartSingleplayerButton = Button.builder(getToggleText("povdloadervirld.config.autoStartSingleplayer", cfg.isAutoStartSingleplayer()), b -> { cfg.setAutoStartSingleplayer(!cfg.isAutoStartSingleplayer()); b.setMessage(getToggleText("povdloadervirld.config.autoStartSingleplayer", cfg.isAutoStartSingleplayer())); }).bounds(rightX, y0 + (h + sp) * 3, rightW, h).build();
      this.exportWithTexturePackButton = Button.builder(getToggleText("povdloadervirld.config.exportWithTexturePack", cfg.isExportWithTexturePack()), b -> { cfg.setExportWithTexturePack(!cfg.isExportWithTexturePack()); b.setMessage(getToggleText("povdloadervirld.config.exportWithTexturePack", cfg.isExportWithTexturePack())); }).bounds(rightX, y0, rightW, h).build();
      this.saveContainersButton = Button.builder(getToggleText("povdloadervirld.config.saveContainers", cfg.isSaveContainers()), b -> { cfg.setSaveContainers(!cfg.isSaveContainers()); b.setMessage(getToggleText("povdloadervirld.config.saveContainers", cfg.isSaveContainers())); }).bounds(rightX, y0 + (h + sp), rightW, h).build();
      this.addRenderableWidget(Button.builder(Component.translatable("povdloadervirld.config.reset"), b -> resetAll()).bounds(leftX, this.height - 50, leftW, h).build());
      this.addRenderableWidget(Button.builder(Component.translatable("povdloadervirld.config.done"), b -> onClose()).bounds(this.width / 2 - 100, this.height - 30, 200, h).build());
      updateVis(); updateCatBtns();
   }
   private void switchCat(Category c) { this.currentCategory = c; updateVis(); updateCatBtns(); }
   private void updateCatBtns() {
      this.generalButton.setMessage(Component.translatable("povdloadervirld.config.category.general").copy().withStyle(this.currentCategory == Category.GENERAL ? ChatFormatting.YELLOW : ChatFormatting.WHITE));
      this.exportButton.setMessage(Component.translatable("povdloadervirld.config.category.export").copy().withStyle(this.currentCategory == Category.EXPORT ? ChatFormatting.YELLOW : ChatFormatting.WHITE));
   }
   private Component getToggleText(String key, boolean val) {
      var status = Component.translatable(val ? "povdloadervirld.config.on" : "povdloadervirld.config.off").withStyle(val ? ChatFormatting.GREEN : ChatFormatting.RED);
      return Component.translatable(key).copy().append(": ").append(status);
   }
   private void resetAll() {
      var cfg = ModConfig.getInstance(); cfg.resetToDefaults();
      this.autoExportServerButton.setMessage(getToggleText("povdloadervirld.config.autoExportServer", cfg.isAutoExportServer()));
      this.autoExportSingleplayerButton.setMessage(getToggleText("povdloadervirld.config.autoExportSingleplayer", cfg.isAutoExportSingleplayer()));
      this.autoStartServerButton.setMessage(getToggleText("povdloadervirld.config.autoStartServer", cfg.isAutoStartServer()));
      this.autoStartSingleplayerButton.setMessage(getToggleText("povdloadervirld.config.autoStartSingleplayer", cfg.isAutoStartSingleplayer()));
      this.exportWithTexturePackButton.setMessage(getToggleText("povdloadervirld.config.exportWithTexturePack", cfg.isExportWithTexturePack()));
      this.saveContainersButton.setMessage(getToggleText("povdloadervirld.config.saveContainers", cfg.isSaveContainers()));
   }
   private void updateVis() {
      this.removeWidget(this.autoExportServerButton); this.removeWidget(this.autoExportSingleplayerButton);
      this.removeWidget(this.autoStartServerButton); this.removeWidget(this.autoStartSingleplayerButton);
      this.removeWidget(this.exportWithTexturePackButton); this.removeWidget(this.saveContainersButton);
      if (this.currentCategory == Category.GENERAL) {
         this.addRenderableWidget(this.autoExportServerButton); this.addRenderableWidget(this.autoExportSingleplayerButton);
         this.addRenderableWidget(this.autoStartServerButton); this.addRenderableWidget(this.autoStartSingleplayerButton);
      } else {
         this.addRenderableWidget(this.exportWithTexturePackButton); this.addRenderableWidget(this.saveContainersButton);
      }
   }
   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      graphics.centeredText(this.font, Component.translatable("povdloadervirld.config.title"), this.width / 2, 12, 0xFFFFFFFF);
      var cat = this.currentCategory == Category.GENERAL ? Component.translatable("povdloadervirld.config.category.general") : Component.translatable("povdloadervirld.config.category.export");
      graphics.text(this.font, cat, 190, 12, 0xFFAAAAAA, true);
   }
   @Override
   public void onClose() { this.minecraft.setScreenAndShow(this.parent); }
   private enum Category { GENERAL, EXPORT }
}
