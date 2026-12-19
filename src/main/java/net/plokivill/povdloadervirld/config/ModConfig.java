package net.plokivill.povdloadervirld.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

@Environment(EnvType.CLIENT)
public class ModConfig {
   private static final String CONFIG_FILE_NAME = "povdloadervirld_config.nbt";
   private boolean autoExportServer = false;
   private boolean autoExportSingleplayer = true;
   private boolean autoStartServer = false;
   private boolean autoStartSingleplayer = false;
   private boolean exportWithTexturePack = true;
   private boolean saveContainers = false;
   private static ModConfig instance;

   private ModConfig() {
      this.load();
   }

   public static ModConfig getInstance() {
      if (instance == null) {
         instance = new ModConfig();
      }
      return instance;
   }

   public boolean isAutoExportServer() { return this.autoExportServer; }
   public void setAutoExportServer(boolean val) { this.autoExportServer = val; this.save(); }

   public boolean isAutoExportSingleplayer() { return this.autoExportSingleplayer; }
   public void setAutoExportSingleplayer(boolean val) { this.autoExportSingleplayer = val; this.save(); }

   public boolean isExportWithTexturePack() { return this.exportWithTexturePack; }
   public void setExportWithTexturePack(boolean val) { this.exportWithTexturePack = val; this.save(); }

   public boolean isSaveContainers() { return this.saveContainers; }
   public void setSaveContainers(boolean val) { this.saveContainers = val; this.save(); }

   public boolean isAutoStartServer() { return this.autoStartServer; }
   public void setAutoStartServer(boolean val) { this.autoStartServer = val; this.save(); }

   public boolean isAutoStartSingleplayer() { return this.autoStartSingleplayer; }
   public void setAutoStartSingleplayer(boolean val) { this.autoStartSingleplayer = val; this.save(); }

   private Path getConfigPath() {
      return FabricLoader.getInstance().getGameDir().resolve(CONFIG_FILE_NAME);
   }

   public void save() {
      CompoundTag nbt = new CompoundTag();
      nbt.putBoolean("AutoExportServer", this.autoExportServer);
      nbt.putBoolean("AutoExportSingleplayer", this.autoExportSingleplayer);
      nbt.putBoolean("AutoStartServer", this.autoStartServer);
      nbt.putBoolean("AutoStartSingleplayer", this.autoStartSingleplayer);
      nbt.putBoolean("ExportWithTexturePack", this.exportWithTexturePack);
      nbt.putBoolean("SaveContainers", this.saveContainers);

      try {
         NbtIo.writeCompressed(nbt, this.getConfigPath());
      } catch (IOException e) {
         System.out.println("[Povdloader VIrld] Failed to save config: " + e.getMessage());
      }
   }

   public void load() {
      File configFile = this.getConfigPath().toFile();
      if (configFile.exists()) {
         try {
            CompoundTag nbt = NbtIo.readCompressed(configFile.toPath(), NbtAccounter.unlimitedHeap());
            if (nbt == null) return;

            if (nbt.contains("AutoExport")) {
               this.autoExportServer = nbt.getBooleanOr("AutoExport", false);
            } else if (nbt.contains("AutoExportServer")) {
               this.autoExportServer = nbt.getBooleanOr("AutoExportServer", false);
            }
            this.autoExportSingleplayer = nbt.getBooleanOr("AutoExportSingleplayer", true);
            this.exportWithTexturePack = nbt.getBooleanOr("ExportWithTexturePack", true);
            this.saveContainers = nbt.getBooleanOr("SaveContainers", false);
            this.autoStartServer = nbt.getBooleanOr("AutoStartServer", false);
            this.autoStartSingleplayer = nbt.getBooleanOr("AutoStartSingleplayer", false);
         } catch (IOException e) {
            System.out.println("[Povdloader VIrld] Failed to load config: " + e.getMessage());
         }
      }
   }

   public void resetToDefaults() {
      this.autoExportServer = false;
      this.autoExportSingleplayer = true;
      this.autoStartServer = false;
      this.autoStartSingleplayer = false;
      this.exportWithTexturePack = true;
      this.saveContainers = false;
      this.save();
   }
}