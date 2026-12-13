package dev.priyme.legitcrystalmacro.gui.modern;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.config.ProfileManager;
import dev.priyme.legitcrystalmacro.ui.ModuleCategory;
import dev.priyme.legitcrystalmacro.ui.ModuleRegistry;
import dev.priyme.legitcrystalmacro.ui.RenderContext;
import dev.priyme.legitcrystalmacro.ui.TextureSprite;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;

public class ClickGuiScreen extends AbstractModernScreen {
   public static String sessionUid = "";
   public static boolean connected;
   private final Object parentScreen;
   private final GuiModuleList moduleList = new GuiModuleList();
   private final List<String> categories = this.moduleList.categories.keySet().stream().filter(var0 -> !var0.equals("Configs")).toList();
   private final ProfileActions profileActions = new ProfileActions();
   private final GuiTextField searchField = new GuiTextField(100);
   private final GuiTextField profileNameField = new GuiTextField(96);
   private final ParticleSystem particles = new ParticleSystem();
   private final List<ModuleRegistry.Module> allModules = this.moduleList.getAllModules();
   private final IdentityHashMap<ModuleRegistry.Module, Integer> moduleIndex = new IdentityHashMap<>();
   private final float[] moduleToggleAnim = new float[this.allModules.size()];
   private final float[] moduleHoverAnim = new float[this.allModules.size()];
   private final float[] moduleGlowAnim = new float[this.allModules.size()];
   private final float[] moduleRevealAnim = new float[this.allModules.size()];
   private final boolean[] moduleEnabled = new boolean[this.allModules.size()];
   private final float[] categoryHoverAnim = new float[this.categories.size() + 1];
   private final IdentityHashMap<ModuleRegistry.Setting, Integer> settingIndex = new IdentityHashMap<>();
   private final float[] settingToggleAnim;
   private final Map<Integer, String> keyNameCache = new HashMap<>();
   private Rect panelRect;
   private GuiRenderer renderer;
   private String selectedCategory;
   private String lastSearch = "";
   private String playerName = "";
   private String playerUidLabel = "";
   private List<ModuleRegistry.Module> filteredModules = List.of();
   private boolean activeOnly;
   private boolean sidebarExpanded;
   private boolean closing;
   private boolean needsRefresh = true;
   private boolean textFocusActive;
   private ModuleRegistry.Module selectedModule;
   private ModuleRegistry.Module settingsModule;
   private ModuleRegistry.Module listeningModule;
   private ModuleRegistry.Setting listeningSetting;
   private ModuleRegistry.Setting draggingSetting;
   private float sidebarWidth = 56.0F;
   private float openProgress;
   private float settingsPanelProgress;
   private float moduleScroll;
   private float moduleScrollTarget;
   private float settingsScroll;
   private float settingsScrollTarget;
   private float profileScroll;
   private float profileScrollTarget;
   private float searchWidth = 128.0F;
   private float guiScale = MacroConfig.get() != null && MacroConfig.get().modernGuiScale >= 0.6F ? MacroConfig.get().modernGuiScale : 0.8F;
   private boolean draggingScale;
   private double dragStartX;
   private float dragStartScale;
   private float sidebarWidthFrom = 56.0F;
   private float sidebarWidthTo = 56.0F;
   private float sidebarWidthProgress = 1.0F;
   private float indicatorFrom = -1.0F;
   private float indicatorTo = -1.0F;
   private float indicatorY = -1.0F;
   private float indicatorProgress = 1.0F;
   private float activeCountAnim = -1.0F;
   private float pulseTimer;
   private long lastFrameTime;
   private Object pressBounceKey;
   private long pressBounceStart;
   private int settingsPanelX = 418;
   private int moduleScrollMax;
   private int settingsScrollMax;
   private static final int moduleGridTop = 64;
   private static final int moduleGridHeight = 302;
   private static final int settingsPanelWidth = 250;
   private static final int settingsContentTop = 116;
   private static final int settingsContentViewHeight = 228;

   public ClickGuiScreen() {
      this(null);
   }

   public ClickGuiScreen(Object var1) {
      this.parentScreen = var1;
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.modernGuiScale >= 0.6F && var2.modernGuiScale <= 1.4F) {
         this.guiScale = var2.modernGuiScale;
      }

      if (var2 != null && !var2.modernGuiAnimations) {
         this.openProgress = 1.0F;
      }

      int var3 = 0;

      for (ModuleRegistry.Module var5 : this.allModules) {
         for (ModuleRegistry.Setting var7 : var5.settings) {
            if (var7.type == ModuleRegistry.OptionType.BOOLEAN) {
               var3++;
            }
         }
      }

      this.settingToggleAnim = new float[var3];
      int var10 = 0;

      for (int var11 = 0; var11 < this.allModules.size(); var11++) {
         ModuleRegistry.Module var12 = this.allModules.get(var11);
         this.moduleIndex.put(var12, var11);
         boolean var13 = var12.isEnabled();
         this.moduleEnabled[var11] = var13;
         this.moduleToggleAnim[var11] = var13 ? 1.0F : 0.0F;
         this.moduleGlowAnim[var11] = 1.0F;
         this.moduleRevealAnim[var11] = var2 != null && !var2.modernGuiAnimations ? 1.0F : 0.0F;

         for (ModuleRegistry.Setting var9 : var12.settings) {
            if (var9.type == ModuleRegistry.OptionType.BOOLEAN) {
               this.settingIndex.put(var9, var10);
               this.settingToggleAnim[var10++] = Boolean.TRUE.equals(var9.valueGetter.get()) ? 1.0F : 0.0F;
            }
         }
      }

      this.activeCountAnim = (float)this.moduleList.getActiveModuleCount();
      this.selectedCategory = this.categories.isEmpty() ? "" : this.categories.getFirst();
      this.refreshModules();
   }

   public GuiModuleList getModuleList() {
      return this.moduleList;
   }

   public Rect getPanelRect() {
      return this.panelRect;
   }

   public List<ModuleRegistry.Module> getFilteredModules() {
      return this.filteredModules;
   }

   public void requestClose() {
      if (!this.isAnimationsEnabled()) {
         this.closeScreen();
      } else {
         this.closing = !this.closing;
      }
   }

   private boolean isAnimationsEnabled() {
      MacroConfig var1 = MacroConfig.get();
      return var1 == null || var1.modernGuiAnimations;
   }

   private void resetModuleReveal() {
      boolean var1 = this.isAnimationsEnabled();

      for (int var2 = 0; var2 < this.filteredModules.size(); var2++) {
         Integer var3 = this.moduleIndex.get(this.filteredModules.get(var2));
         if (var3 != null) {
            this.moduleRevealAnim[var3] = var1 ? -var2 * 0.08571429F : 1.0F;
         }
      }
   }

   private void refreshModules() {
      this.filteredModules = this.moduleList.filterModules(this.selectedCategory, this.activeOnly, this.searchField.text);
      this.lastSearch = this.searchField.text;
      this.needsRefresh = false;
      this.resetModuleReveal();
   }

   private static float moveTowards(float var0, float var1, float var2, float var3) {
      if (var3 <= 0.0F) {
         return var1;
      } else {
         float var4 = var2 / var3;
         return var0 < var1 ? Math.min(var1, var0 + var4) : Math.max(var1, var0 - var4);
      }
   }

   private static float smoothTowards(float var0, float var1, float var2, float var3) {
      return var1 + (var0 - var1) * (float)Math.exp(-var3 * var2);
   }

   private static float easeOutCubic(float var0) {
      var0 = Math.clamp(var0, 0.0F, 1.0F);
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   private static float easeOutBack(float var0) {
      var0 = Math.clamp(var0, 0.0F, 1.0F);
      float var1 = 1.35F;
      float var2 = var1 + 1.0F;
      float var3 = var0 - 1.0F;
      return 1.0F + var2 * var3 * var3 * var3 + var1 * var3 * var3;
   }

   private static float easeOutClick(float var0) {
      return easeOutCubic(var0);
   }

   private void saveConfigChanges() {
      this.profileActions.activeProfile = "";
      MacroConfig.get().save();
   }

   private void syncTextFieldFocus() {
      boolean var1 = this.searchField.focused || this.profileNameField.focused;
      if (var1 != this.textFocusActive) {
         this.textFocusActive = var1;
         this.onClose(var1);
      }
   }

   private void clearPendingInputs() {
      this.listeningModule = null;
      this.listeningSetting = null;
      this.draggingSetting = null;
   }

   private void selectCategory(String var1) {
      boolean var2 = !Objects.equals(this.selectedCategory, var1);
      this.selectedCategory = var1;
      this.activeOnly = false;
      this.searchField.setText("");
      this.moduleScroll = this.moduleScrollTarget = this.profileScroll = this.profileScrollTarget = 0.0F;
      this.selectedModule = null;
      this.clearPendingInputs();
      this.needsRefresh = true;
      this.searchField.focused = this.profileNameField.focused = false;
      if (var1.equals("Configs")) {
         this.profileActions.refreshProfiles();
      } else if (var2) {
         this.refreshModules();
      }

      this.syncTextFieldFocus();
   }

   private void openModuleSettings(ModuleRegistry.Module var1) {
      this.selectedModule = var1;
      this.settingsModule = var1;
      this.settingsScroll = this.settingsScrollTarget = 0.0F;
      this.clearPendingInputs();
      this.searchField.focused = this.profileNameField.focused = false;
      this.syncTextFieldFocus();
   }

   @Override
   public void closeScreen() {
      MacroConfig var1 = MacroConfig.get();
      if (var1 != null) {
         var1.modernGuiScale = this.guiScale;
         var1.save();
      }

      this.onClose(false);
      InputUtil.setScreen(this.parentScreen);
   }

   @Override
   protected void initRenderer(RenderContext var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.modernGuiScale >= 0.6F && var2.modernGuiScale <= 1.4F) {
         this.guiScale = var2.modernGuiScale;
      }

      this.renderer = new GuiRenderer(var1, this.getGuiTexture(var1));
   }

   @Override
   public void renderScreen(RenderContext var1, int var2, int var3, float var4) {
      if (this.renderer == null || this.renderer.context != var1) {
         this.renderer = new GuiRenderer(var1, this.getGuiTexture(var1));
      }

      long var5 = System.nanoTime();
      float var7 = this.lastFrameTime == 0L ? 0.016F : Math.clamp((float)(var5 - this.lastFrameTime) / 1.0E9F, 1.0E-4F, 0.05F);
      this.lastFrameTime = var5;
      boolean var8 = this.isAnimationsEnabled();
      if (!var8) {
         this.openProgress = this.closing ? 0.0F : 1.0F;
      } else {
         this.openProgress = moveTowards(this.openProgress, this.closing ? 0.0F : 1.0F, var7, 0.18F);
      }

      if (this.closing && this.openProgress <= 0.0F) {
         this.closeScreen();
      } else {
         float var9 = var8 ? easeOutCubic(this.openProgress) : this.openProgress;
         float var10 = this.sidebarExpanded ? 178.0F : 56.0F;
         if (var10 != this.sidebarWidthTo) {
            this.sidebarWidthFrom = this.sidebarWidth;
            this.sidebarWidthTo = var10;
            this.sidebarWidthProgress = 0.0F;
         }

         if (!var8) {
            this.sidebarWidthProgress = 1.0F;
            this.sidebarWidth = var10;
         } else {
            this.sidebarWidthProgress = Math.min(1.0F, this.sidebarWidthProgress + var7 / 0.3F);
            this.sidebarWidth = this.sidebarWidthFrom + (this.sidebarWidthTo - this.sidebarWidthFrom) * easeOutCubic(this.sidebarWidthProgress);
         }

         this.panelRect = Rect.createPanelRect(this.getScreenWidth(), this.getScreenHeight(), this.guiScale, this.sidebarWidth, var9);
         double var11 = this.panelRect.snapGridX(var2);
         double var13 = this.panelRect.snapGridY(var3);
         this.searchWidth = var8
            ? smoothTowards(this.searchWidth, this.searchField.focused ? 160.0F : 128.0F, var7, 16.0F)
            : (this.searchField.focused ? 160.0F : 128.0F);
         this.settingsPanelProgress = var8
            ? moveTowards(this.settingsPanelProgress, this.selectedModule == null ? 0.0F : 1.0F, var7, 0.22F)
            : (this.selectedModule == null ? 0.0F : 1.0F);
         if (this.selectedModule != null) {
            this.settingsModule = this.selectedModule;
         } else if (this.settingsPanelProgress < 0.005F) {
            this.settingsPanelProgress = 0.0F;
            this.settingsModule = null;
         }

         this.settingsPanelX = 418 + Math.round(18.0F * (1.0F - easeOutCubic(this.settingsPanelProgress)));
         this.pulseTimer = (this.pulseTimer + var7) % 0.8F;
         if (this.needsRefresh || !this.lastSearch.equals(this.searchField.text)) {
            this.refreshModules();
         }

         float var15 = (float)this.moduleList.getActiveModuleCount();
         if (!(this.activeCountAnim < 0.0F) && var8) {
            float var16 = Math.max(1.0F, Math.abs(var15 - this.activeCountAnim));
            this.activeCountAnim = moveTowards(this.activeCountAnim, var15, var7 * var16, 0.2F);
         } else {
            this.activeCountAnim = var15;
         }

         for (int var19 = 0; var19 < this.allModules.size(); var19++) {
            ModuleRegistry.Module var17 = this.allModules.get(var19);
            boolean var18 = var17.isEnabled();
            if (var18 != this.moduleEnabled[var19]) {
               this.moduleEnabled[var19] = var18;
               if (var18) {
                  this.moduleGlowAnim[var19] = 0.0F;
               }

               if (this.activeOnly) {
                  this.needsRefresh = true;
               }
            }

            if (!var8) {
               this.moduleToggleAnim[var19] = var18 ? 1.0F : 0.0F;
               this.moduleGlowAnim[var19] = 1.0F;
               this.moduleRevealAnim[var19] = 1.0F;
            } else {
               this.moduleToggleAnim[var19] = moveTowards(this.moduleToggleAnim[var19], var18 ? 1.0F : 0.0F, var7, 0.22F);
               if (this.moduleGlowAnim[var19] < 1.0F) {
                  this.moduleGlowAnim[var19] = Math.min(1.0F, this.moduleGlowAnim[var19] + var7 / 0.55F);
               }

               if (this.moduleRevealAnim[var19] < 1.0F) {
                  this.moduleRevealAnim[var19] = Math.min(1.0F, this.moduleRevealAnim[var19] + var7 / 0.35F);
               }
            }
         }

         if (this.needsRefresh) {
            this.refreshModules();
         }

         this.moduleScrollMax = Math.max(0, (this.filteredModules.size() + 2) / 3 * 84 - 10 - 302);
         this.moduleScrollTarget = Math.clamp(this.moduleScrollTarget, 0.0F, (float)this.moduleScrollMax);
         this.moduleScroll = var8 ? smoothTowards(this.moduleScroll, this.moduleScrollTarget, var7, 18.0F) : this.moduleScrollTarget;
         this.settingsScroll = var8 ? smoothTowards(this.settingsScroll, this.settingsScrollTarget, var7, 18.0F) : this.settingsScrollTarget;
         this.profileScroll = var8 ? smoothTowards(this.profileScroll, this.profileScrollTarget, var7, 18.0F) : this.profileScrollTarget;
         if (this.draggingSetting != null) {
            this.updateSliderFromMouse(var11);
         }

         this.playerName = var1.getUsername();
         if (this.playerName == null || this.playerName.isBlank()) {
            this.playerName = "Player";
         }

         this.playerUidLabel = sessionUid.isEmpty() ? "Local player" : "UID " + sessionUid.substring(0, Math.min(8, sessionUid.length()));
         var1.setOpacity(var9);
         var1.pushMatrix();
         var1.translate(this.panelRect.x(), this.panelRect.y());
         var1.scale(this.panelRect.scale(), this.panelRect.scale());
         var1.drawSprite(TextureSprite.SHADOW_PANEL, -20, -14, 720, 448, 1073741824);
         this.renderer.drawRoundedRect(0, 0, 680, 410, 16, -234157297);
         this.renderer.drawRoundedRectBorder(0, 0, 680, 410, 16, 352321535);
         var1.enableScissor(2, 2, 676, 406);
         this.particles.render(this.renderer, var7, var11, var13, var8);
         var1.disableScissor();
         this.drawSidebar(var11, var13, var7, var8);
         if (this.settingsModule != null) {
            var1.enableScissor(this.panelRect.contentLeft(), 2, Math.max(0, this.settingsPanelX - this.panelRect.contentLeft()), 406);
         }

         if (this.selectedCategory.equals("Configs")) {
            this.drawProfilesPage(var11, var13);
         } else {
            this.drawModuleToolbar(var11, var13);
            this.drawModuleGrid(var11, var13, var7, var8);
            this.drawStatusBar(var11, var13);
         }

         if (this.settingsModule != null) {
            var1.disableScissor();
         }

         if (this.settingsModule != null && this.settingsPanelProgress > 0.0F) {
            var1.newRootLayer();
            this.drawSettingsPanel(var11, var13, var7, var8);
         }

         if (this.settingsModule == null && this.sidebarWidth < 58.0F) {
            this.drawSidebarTooltips(var11, var13);
         }

         var1.popMatrix();
         var1.setOpacity(1.0F);
      }
   }

   private void drawSidebar(double var1, double var3, float var5, boolean var6) {
      int var7 = Math.round(this.sidebarWidth);
      float var8 = Math.clamp((this.sidebarWidth - 68.0F) / 110.0F, 0.0F, 1.0F);
      float var9 = var6 ? easeOutCubic(var8) : var8;
      this.renderer.context.enableScissor(1, 1, var7 - 1, 408);
      this.renderer.drawRoundedRect(1, 1, var7 - 1, 408, 16, 1493172224);
      this.renderer.context.fill(var7 - 1, 16, 1, 378, 268435455);
      int var10 = 62 + Math.max(0, (250 - this.categories.size() * 40) / 2);
      int var11 = this.categories.indexOf(this.selectedCategory);
      float var12 = this.selectedCategory.equals("Configs") ? 323.0F : (var11 >= 0 ? var10 + var11 * 40.0F : var10);
      if (!(this.indicatorY < 0.0F) && var6) {
         if (Math.abs(var12 - this.indicatorTo) > 0.5F) {
            this.indicatorFrom = this.indicatorY;
            this.indicatorTo = var12;
            this.indicatorProgress = 0.0F;
         }
      } else {
         this.indicatorFrom = this.indicatorTo = this.indicatorY = var12;
         this.indicatorProgress = 1.0F;
      }

      if (this.indicatorProgress < 1.0F) {
         this.indicatorProgress = Math.min(1.0F, this.indicatorProgress + var5 / 0.3F);
         this.indicatorY = this.indicatorFrom + (this.indicatorTo - this.indicatorFrom) * easeOutBack(this.indicatorProgress);
      } else {
         this.indicatorY = this.indicatorTo;
      }

      int var13 = Math.round(this.indicatorY);
      int var14 = this.selectedCategory.equals("Configs") ? 34 : 36;
      this.renderer.drawRoundedRect(10, var13, var7 - 20, var14, 11, 653541214);
      this.renderer.drawRoundedRect(10, var13 + (var14 - 16) / 2, 3, 16, 2, -770210);
      this.renderer.drawShadow(11, var13 + var14 / 2, 9, 1626619742);

      for (int var15 = 0; var15 < this.categories.size(); var15++) {
         String var16 = this.categories.get(var15);
         int var17 = var10 + var15 * 40;
         boolean var18 = this.selectedCategory.equals(var16);
         boolean var19 = Rect.isInside(var1, var3, 10.0, var17, var7 - 20, 36.0);
         this.categoryHoverAnim[var15] = var6 ? moveTowards(this.categoryHoverAnim[var15], var19 ? 1.0F : 0.0F, var5, 0.16F) : (var19 ? 1.0F : 0.0F);
         float var20 = this.categoryHoverAnim[var15];
         if (!var18 && var20 > 0.01F) {
            this.renderer.drawRoundedRect(10, var17, var7 - 20, 36, 11, GuiRenderer.withAlpha(184549375, var20));
         }

         String var21 = Integer.toString(this.moduleList.categories.get(var16).size());
         int var22 = this.renderer.getTextWidth(var21, 10, false) + 12;
         this.renderer.drawRoundedRect(var7 - var22 - 16, var17 + 9, var22, 18, 4, GuiRenderer.withAlpha(1711276032, var9));
      }

      this.renderer.context.fill(11, 316, Math.max(0, var7 - 22), 1, 268435455);
      boolean var27 = this.selectedCategory.equals("Configs");
      boolean var28 = Rect.isInside(var1, var3, 10.0, 323.0, var7 - 20, 34.0);
      int var29 = this.categories.size();
      this.categoryHoverAnim[var29] = var6 ? moveTowards(this.categoryHoverAnim[var29], var28 ? 1.0F : 0.0F, var5, 0.16F) : (var28 ? 1.0F : 0.0F);
      if (!var27 && this.categoryHoverAnim[var29] > 0.01F) {
         this.renderer.drawRoundedRect(10, 323, var7 - 20, 34, 11, GuiRenderer.withAlpha(184549375, this.categoryHoverAnim[var29]));
      }

      this.renderer.drawRoundedRect(10, 364, var7 - 20, 35, 11, 100663295);
      this.renderer.drawRoundedRectBorder(10, 364, var7 - 20, 35, 11, 184549375);
      this.renderer.context.newRootLayer();
      this.renderer.context.drawLogo(16, 18, 24);
      this.renderer.drawText("CPvP Macros", 54, 19, 12, GuiRenderer.withAlpha(-1, var9), true);
      this.renderer.drawText("v3.7", 54, 34, 9, GuiRenderer.withAlpha(-298619, var9), false);
      this.renderer.drawText(this.sidebarExpanded ? "<" : "+", 151, 23, 12, GuiRenderer.withAlpha(-9342598, var9), true);

      for (int var30 = 0; var30 < this.categories.size(); var30++) {
         String var32 = this.categories.get(var30);
         int var33 = var10 + var30 * 40;
         boolean var34 = this.selectedCategory.equals(var32);
         float var35 = this.categoryHoverAnim[var30];
         int var23 = GuiRenderer.blendColors(-9342598, -1776409, var35);
         int var24 = var34 ? -298619 : var23;
         this.renderer.drawCategoryIcon(ModuleCategory.byLabel(var32), 20, var33 + 10, 16, var24);
         this.renderer.drawTextVerticallyCentered(var32, 49, var33, 36, 12, GuiRenderer.withAlpha(var24, var9), false);
         String var25 = Integer.toString(this.moduleList.categories.get(var32).size());
         int var26 = this.renderer.getTextWidth(var25, 10, false) + 12;
         this.renderer
            .drawTextCentered(
               var25,
               var7 - var26 - 16,
               var33 + 9,
               var26,
               18,
               10,
               GuiRenderer.withAlpha(var34 ? -154449 : GuiRenderer.blendColors(-9342598, -1776409, var35 * 0.5F), var9),
               false
            );
      }

      int var31 = var27 ? -298619 : GuiRenderer.blendColors(-9342598, -1776409, this.categoryHoverAnim[var29]);
      this.renderer.drawCategoryIcon(ModuleCategory.CONFIGS, 20, 332, 16, var31);
      this.renderer.drawTextVerticallyCentered("Configs", 49, 323, 34, 12, GuiRenderer.withAlpha(var31, var9), false);
      if (!this.renderer.context.drawAvatar(18, 372, 20)) {
         this.renderer.drawCategoryIcon(ModuleCategory.PLAYER, 18, 372, 20, -9342598);
      }

      this.renderer.drawTextTruncated(this.playerName, 49, 376, 11, GuiRenderer.withAlpha(-1776409, var9), var7 - 59, true);
      this.renderer.context.newRootLayer();
      this.renderer.drawCircle(31, 386, 8, -234157297);
      this.renderer.drawCircle(33, 388, 4, connected ? -15681151 : -9342598);
      this.renderer.context.disableScissor();
   }

   private void drawSidebarTooltips(double var1, double var3) {
      if (Rect.isInside(var1, var3, 12.0, 14.0, 32.0, 32.0)) {
         this.drawTooltip("Expand sidebar", "", 64, 16);
      } else {
         int var5 = 62 + Math.max(0, (250 - this.categories.size() * 40) / 2);

         for (int var6 = 0; var6 < this.categories.size(); var6++) {
            if (Rect.isInside(var1, var3, 10.0, var5 + var6 * 40, 36.0, 36.0)) {
               String var7 = this.categories.get(var6);
               this.drawTooltip(var7 + " · " + this.moduleList.categories.get(var7).size() + " modules", "", 64, var5 + var6 * 40 + 5);
               return;
            }
         }

         if (Rect.isInside(var1, var3, 10.0, 323.0, 36.0, 34.0)) {
            this.drawTooltip("Configs", "", 64, 328);
         }
      }
   }

   private void drawTooltip(String var1, String var2, int var3, int var4) {
      int var5 = var2.isEmpty() ? Math.min(240, this.renderer.getTextWidth(var1, 11, true) + 20) : 240;
      List var6 = var2.isEmpty() ? List.of() : this.renderer.context.wrapLines(var2, 242);
      int var7 = var6.isEmpty() ? 26 : 32 + var6.size() * 13;
      var3 = Math.clamp((long)var3, this.panelRect.contentLeft(), 664 - var5);
      var4 = Math.clamp((long)var4, 12, 373 - var7);
      this.renderer.context.newRootLayer();
      this.renderer.drawRoundedRect(var3, var4, var5, var7, 7, -233828074);
      this.renderer.drawRoundedRectBorder(var3, var4, var5, var7, 7, 1090519039);
      this.renderer.drawTextTruncated(var1, var3 + 10, GuiRenderer.centerBaselineY(var4 + 5, 18, 11), 11, -1776409, var5 - 20, true);

      for (int var8 = 0; var8 < var6.size(); var8++) {
         this.renderer.drawText((String)var6.get(var8), var3 + 10, var4 + 29 + var8 * 13, 10, -6184534, false);
      }
   }

   private void drawModuleToolbar(double var1, double var3) {
      int var5 = this.panelRect.contentLeft();
      short var6 = 664;
      String var7 = this.searchField.text.strip().isEmpty() ? this.selectedCategory : "Search";
      this.renderer.drawTextVerticallyCentered(var7, var5, 16, 24, 14, -1, true);
      int var8 = var5 + this.renderer.getTextWidth(var7, 14, true) + 8;
      this.renderer.drawRoundedRect(var8, 17, 25, 20, 5, 234881023);
      this.renderer.drawTextCentered(Integer.toString(this.filteredModules.size()), var8, 17, 25, 20, 10, -6184534, false);
      int var9 = var8 + 34;
      this.renderer.drawRoundedRect(var9, 16, 81, 24, 7, 1711276032);
      this.renderer.drawRoundedRect(var9 + (this.activeOnly ? 38 : 2), 18, this.activeOnly ? 41 : 34, 20, 5, -770210);
      this.renderer.drawTextCentered("All", var9 + 2, 18, 34, 20, 10, this.activeOnly ? -9342598 : -1, false);
      this.renderer.drawTextCentered("Active", var9 + 38, 18, 41, 20, 10, this.activeOnly ? -1 : -9342598, false);
      int var10 = Math.min(Math.round(this.searchWidth), Math.max(88, var6 - var9 - 94));
      int var11 = var6 - var10;
      this.searchField.renderWithIcon(this.renderer, var11, 16, var10, "Search modules...", true);
      this.renderer.context.fill(var5, 51, this.panelRect.contentWidth(), 1, 268435455);
   }

   private void drawModuleGrid(double var1, double var3, float var5, boolean var6) {
      int var7 = this.panelRect.contentLeft();
      int var8 = this.panelRect.cardWidth();
      float var9 = this.renderer.context.getOpacity();
      this.renderer.context.enableScissor(var7, 64, this.panelRect.contentWidth(), 302);

      for (int var10 = 0; var10 < this.filteredModules.size(); var10++) {
         int var11 = var7 + var10 % 3 * (var8 + 10);
         int var12 = 64 + var10 / 3 * 84 - Math.round(this.moduleScroll);
         if (var12 + 74 >= 50 && var12 <= 380) {
            ModuleRegistry.Module var13 = this.filteredModules.get(var10);
            int var14 = this.moduleIndex.getOrDefault(var13, 0);
            float var15 = Math.clamp(this.moduleRevealAnim[var14], 0.0F, 1.0F);
            float var16 = var6 ? easeOutCubic(var15) : 1.0F;
            if (!(var16 <= 0.005F)) {
               int var17 = Math.round((1.0F - var16) * 8.0F);
               boolean var18 = Rect.isInside(var1, var3, var11, var12, var8, 74.0)
                  && Rect.isInside(var1, var3, var7, 64.0, this.panelRect.contentWidth(), 302.0)
                  && this.settingsModule == null;
               this.moduleHoverAnim[var14] = var6 ? moveTowards(this.moduleHoverAnim[var14], var18 ? 1.0F : 0.0F, var5, 0.16F) : (var18 ? 1.0F : 0.0F);
               float var19 = var6 ? easeOutCubic(this.moduleHoverAnim[var14]) : this.moduleHoverAnim[var14];
               float var20 = var6 ? easeOutCubic(this.moduleToggleAnim[var14]) : this.moduleToggleAnim[var14];
               int var21 = Math.round(var19 * 2.0F);
               int var23 = var12 + var17 - var21;
               this.renderer.context.setOpacity(var9 * var16);
               this.drawPressBounce(var13, var11, var23, var8, 74);
               float var24 = this.moduleGlowAnim[var14];
               if (var24 < 1.0F) {
                  float var25 = easeOutCubic(var24);
                  int var26 = Math.round(var25 * 14.0F);
                  float var27 = (1.0F - var25) * 0.75F;
                  this.renderer
                     .drawRoundedRectBorder(
                        var11 - var26, var23 - var26, var8 + var26 * 2, 74 + var26 * 2, 12 + var26 / 2, GuiRenderer.withAlpha(-770210, var27)
                     );
               }

               this.renderer
                  .drawRoundedRect(var11, var23, var8, 74, 12, GuiRenderer.blendColors(GuiRenderer.blendColors(100663295, 201326591, var19), 16777215, var20));
               if (var20 > 0.005F) {
                  this.renderer.drawRoundedShadow(var11, var23, var8, 74, 12, var20);
               }

               if (var19 > 0.005F) {
                  this.renderer.context.enableScissor(var11 + 1, var23 + 1, var8 - 2, 72);
                  int var35 = (int)Math.round(Math.clamp(var1, (double)var11, (double)(var11 + var8)));
                  int var37 = (int)Math.round(Math.clamp(var3, (double)var23, (double)(var23 + 74)));
                  this.renderer.drawShadow(var35, var37, 68, GuiRenderer.withAlpha(687865855, var19));
                  this.renderer.context.disableScissor();
               }

               int var36 = GuiRenderer.blendColors(268435455, 822083583, var19);
               this.renderer.drawRoundedRectBorder(var11, var23, var8, 74, 12, GuiRenderer.blendColors(var36, 1945386846, var20));
               int var38 = Math.round(var20 * 11.0F);
               if (var20 > 0.01F) {
                  float var39 = easeOutBack(this.moduleToggleAnim[var14]);
                  int var28 = Math.max(2, Math.round(5.0F * var39));
                  int var29 = var11 + 10 + (5 - var28) / 2;
                  int var30 = var23 + 14 + (5 - var28) / 2;
                  this.renderer.drawShadow(var11 + 12, var23 + 16, Math.round(8.0F * var20), GuiRenderer.withAlpha(1895055198, var20));
                  this.renderer.drawCircle(var29, var30, var28, GuiRenderer.withAlpha(-770210, var20));
               }

               this.renderer
                  .drawTextTruncated(
                     var13.name,
                     var11 + 10 + var38,
                     GuiRenderer.centerBaselineY(var23 + 8, 16, 12),
                     12,
                     GuiRenderer.blendColors(-2829096, -1, Math.max(var20, var19)),
                     var8 - 48 - var38,
                     true
                  );
               String var40 = var13.isEnabled() ? "On" : "Off";
               int var41 = GuiRenderer.blendColors(-6184534, -298619, var20);
               this.renderer
                  .drawTextVerticallyCentered(var40, var11 + var8 - 10 - this.renderer.getTextWidth(var40, 10, false), var23 + 9, 16, 10, var41, false);
               this.renderer.drawTextTruncated(var13.description, var11 + 10, var23 + 29, 10, -6184534, var8 - 20, false);
               this.renderer.context.fill(var11 + 10, var23 + 47, var8 - 20, 1, 184549375);
               boolean var42 = this.listeningModule == var13;
               String var43 = var42 ? "[ PRESS KEY ]" : "[" + this.getKeyDisplayName(var13.keyGetter.get()) + "]";
               int var31 = Math.min(var8 - 68, this.renderer.getMonospaceWidth(var43, 9) + 10);
               this.renderer.drawRoundedRect(var11 + 10, var23 + 54, var31, 13, 3, var42 ? 653541214 : 1711276032);
               int var32 = -6184534;
               if (var42) {
                  float var33 = 0.55F + 0.45F * (float)Math.sin(this.pulseTimer * (Math.PI * 5.0 / 2.0));
                  var32 = GuiRenderer.withAlpha(-770210, var33);
               }

               this.renderer
                  .drawMonospaceText(
                     var43,
                     var11 + 10 + Math.max(0, (var31 - this.renderer.getMonospaceWidth(var43, 9)) / 2),
                     GuiRenderer.centerBaselineY(var23 + 54, 13, 9),
                     9,
                     var32,
                     var31 - 6
                  );
               int var44 = var11 + var8 - 23 - this.renderer.getTextWidth("Settings", 9, false);
               int var34 = GuiRenderer.blendColors(-9342598, -298619, var19);
               this.renderer.drawTextVerticallyCentered("Settings", var44, var23 + 51, 19, 9, var34, false);
               this.renderer.drawCategoryIcon(ModuleCategory.OTHER, var11 + var8 - 19, var23 + 57, 9, GuiRenderer.blendColors(-9342598, -770210, var19));
               this.renderer.context.popMatrix();
            }
         }
      }

      this.renderer.context.setOpacity(var9);
      if (this.filteredModules.isEmpty()) {
         this.renderer.drawText("No modules found", var7 + 10, 84, 12, -9342598, false);
      }

      this.renderer.context.disableScissor();
      this.drawScrollbar(663, 64, 302, this.moduleScrollMax, this.moduleScroll);
   }

   private void drawPressBounce(Object var1, int var2, int var3, int var4, int var5) {
      float var6 = 1.0F;
      if (Objects.equals(this.pressBounceKey, var1)) {
         float var7 = (float)(System.nanoTime() - this.pressBounceStart) / 1.0E9F;
         var6 = 1.0F - 0.03F * (var7 < 0.08F ? 1.0F : 1.0F - easeOutClick((var7 - 0.08F) / 0.2F));
         if (var7 >= 0.28F) {
            this.pressBounceKey = null;
         }
      }

      this.renderer.context.pushMatrix();
      this.renderer.context.translate(var2 + var4 / 2.0F, var3 + var5 / 2.0F);
      this.renderer.context.scale(var6, var6);
      this.renderer.context.translate(-var2 - var4 / 2.0F, -var3 - var5 / 2.0F);
   }

   private void drawScrollbar(int var1, int var2, int var3, int var4, float var5) {
      if (var4 > 0) {
         int var6 = Math.max(18, var3 * var3 / (var3 + var4));
         int var7 = var2 + Math.round((var3 - var6) * var5 / var4);
         this.renderer.drawRoundedRect(var1, var7, 3, var6, 2, 822083583);
      }
   }

   private void drawStatusBar(double var1, double var3) {
      int var5 = this.panelRect.contentLeft();
      this.renderer.context.fill(var5, 377, this.panelRect.contentWidth(), 1, 268435455);
      int var6 = Math.round(this.activeCountAnim < 0.0F ? (float)this.moduleList.getActiveModuleCount() : this.activeCountAnim);
      this.renderer.drawTextVerticallyCentered(var6 + " Active Modules", var5, 383, 22, 9, -9342598, false);
      boolean var7 = this.isAnimationsEnabled();
      boolean var8 = Rect.isInside(var1, var3, 456.0, 382.0, 78.0, 22.0);
      this.renderer.drawRoundedRect(456, 382, 78, 22, 6, var7 ? 536100702 : 184549375);
      this.renderer.drawRoundedRectBorder(456, 382, 78, 22, 6, var7 ? 1442070366 : 352321535);
      this.renderer.drawCircle(463, 390, 5, var7 ? -770210 : -9342598);
      this.renderer.drawTextVerticallyCentered("Animation", 472, 382, 22, 9, var7 ? -1 : (var8 ? -1776409 : -9342598), false);
      boolean var9 = Rect.isInside(var1, var3, 538.0, 382.0, 22.0, 22.0);
      if (var9) {
         this.renderer.drawRoundedRect(538, 382, 22, 22, 6, 352321535);
      }

      this.renderer
         .drawCategoryIcon(
            this.particles.mode == 0 ? ModuleCategory.UTILITY : (this.particles.mode == 1 ? ModuleCategory.SURVIVAL : ModuleCategory.UNKNOWN),
            543,
            387,
            12,
            var7 ? -770210 : -9342598
         );
      if (var9 && !this.draggingScale) {
         String var10 = this.particles.getModeName();
         int var11 = this.renderer.getTextWidth(var10, 9, false) + 14;
         this.renderer.context.newRootLayer();
         this.renderer.drawRoundedRect(560 - var11, 359, var11, 20, 6, -233828074);
         this.renderer.drawRoundedRectBorder(560 - var11, 359, var11, 20, 6, 352321535);
         this.renderer.drawText(var10, 567 - var11, 365, 9, -1776409, false);
      }

      short var19 = 564;
      byte var20 = 100;
      boolean var12 = Rect.isInside(var1, var3, var19, 380.0, var20, 26.0);
      this.renderer.drawRoundedRect(var19, 382, var20, 22, 6, !var12 && !this.draggingScale ? 184549375 : 385875967);
      this.renderer.drawRoundedRectBorder(var19, 382, var20, 22, 6, this.draggingScale ? 1727283038 : 352321535);
      float var13 = Math.clamp((this.guiScale - 0.6F) / 0.8F, 0.0F, 1.0F);
      int var14 = var19 + 8;
      byte var15 = 52;
      short var16 = 391;
      this.renderer.drawRoundedRect(var14, var16, var15, 4, 2, -14211286);
      this.renderer.drawRoundedRect(var14, var16, Math.max(2, Math.round(var15 * var13)), 4, 2, -770210);
      int var17 = var14 + Math.round(var15 * var13);
      this.renderer.drawCircle(var17 - 4, var16 - 2, 8, -770210);
      this.renderer.drawCircle(var17 - 2, var16, 4, -1);
      String var18 = Math.round(this.guiScale * 100.0F) + "%";
      this.renderer.drawTextVerticallyCentered(var18, var19 + 65, 382, 22, 9, !var12 && !this.draggingScale ? -6184534 : -1, false);
   }

   private int getSettingY(ModuleRegistry.Setting var1) {
      int var2 = 116 - Math.round(this.settingsScroll);
      if (this.settingsModule != null) {
         for (ModuleRegistry.Setting var4 : this.settingsModule.settings) {
            if (var4 == var1) {
               return var2;
            }

            var2 += GuiModuleList.getSettingHeight(var4) + 6;
         }
      }

      return var2;
   }

   private static int getSettingsHeight(ModuleRegistry.Module var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.settings.size(); var2++) {
         var1 += GuiModuleList.getSettingHeight(var0.settings.get(var2)) + 6;
      }

      return var1;
   }

   private void drawSettingsPanel(double var1, double var3, float var5, boolean var6) {
      ModuleRegistry.Module var7 = this.settingsModule;
      float var8 = this.renderer.context.getOpacity();
      this.renderer.context.setOpacity(var8 * (var6 ? easeOutCubic(this.settingsPanelProgress) : this.settingsPanelProgress));
      this.renderer.context.drawSprite(TextureSprite.SHADOW_PANEL, this.settingsPanelX - 18, -2, 286, 420, 1073741824);
      this.renderer.drawRoundedRect(this.settingsPanelX, 12, 250, 386, 12, -233828074);
      this.renderer.drawRoundedRectBorder(this.settingsPanelX, 12, 250, 386, 12, 452984831);
      this.renderer.drawRoundedRect(this.settingsPanelX + 14, 28, 14, 14, 4, var7.isEnabled() ? -770210 : -14211286);
      if (var7.isEnabled()) {
         this.renderer.drawCategoryIcon(ModuleCategory.UTILITY, this.settingsPanelX + 17, 31, 8, -1);
      }

      this.renderer.drawTextTruncated(var7.name, this.settingsPanelX + 36, GuiRenderer.centerBaselineY(24, 22, 12), 12, -1, 176, true);
      this.renderer.drawText(this.moduleList.getCategoryName(var7), this.settingsPanelX + 36, 43, 10, -9342598, false);
      this.renderer.drawCategoryIcon(ModuleCategory.PANIC, this.settingsPanelX + 221, 29, 12, -9342598);
      this.renderer.context.fill(this.settingsPanelX + 14, 64, 222, 1, 268435455);
      this.renderer.drawTextVerticallyCentered("Toggle key", this.settingsPanelX + 14, 73, 25, 10, -6184534, false);
      boolean var9 = this.listeningModule == var7;
      this.renderer.drawRoundedRect(this.settingsPanelX + 105, 73, 131, 25, 7, 184549375);
      this.renderer.drawRoundedRectBorder(this.settingsPanelX + 105, 73, 131, 25, 7, var9 ? -770210 : 352321535);
      float var10 = 0.55F + 0.45F * (float)Math.sin(this.pulseTimer * (Math.PI * 5.0 / 2.0));
      this.renderer
         .drawTextTruncated(
            var9 ? "[ PRESS KEY ]" : this.getKeyDisplayName(var7.keyGetter.get()),
            this.settingsPanelX + 115,
            GuiRenderer.centerBaselineY(73, 25, 11),
            11,
            var9 ? GuiRenderer.withAlpha(-770210, var10) : -1776409,
            110,
            true
         );
      int var11 = getSettingsHeight(var7);
      this.settingsScrollMax = Math.max(0, var11 - 228);
      this.settingsScrollTarget = Math.clamp(this.settingsScrollTarget, 0.0F, (float)this.settingsScrollMax);
      this.renderer.context.enableScissor(this.settingsPanelX + 8, 116, 234, 228);

      for (int var12 = 0; var12 < var7.settings.size(); var12++) {
         ModuleRegistry.Setting var13 = var7.settings.get(var12);
         int var14 = this.getSettingY(var13);
         int var15 = GuiModuleList.getSettingHeight(var13);
         if (var14 + var15 >= 116 && var14 <= 344) {
            this.renderer
               .drawTextTruncated(
                  var13.name,
                  this.settingsPanelX + 14,
                  GuiRenderer.centerBaselineY(var14, 18, 10),
                  10,
                  -6184534,
                  var13.type == ModuleRegistry.OptionType.BOOLEAN ? 175 : 155,
                  false
               );
            switch (var13.type) {
               case BOOLEAN:
                  boolean var25 = (Boolean)var13.valueGetter.get();
                  Integer var27 = this.settingIndex.get(var13);
                  float var30 = var27 != null ? this.settingToggleAnim[var27] : (var25 ? 1.0F : 0.0F);
                  float var32 = var6 ? moveTowards(var30, var25 ? 1.0F : 0.0F, var5, 0.16F) : (var25 ? 1.0F : 0.0F);
                  if (var27 != null) {
                     this.settingToggleAnim[var27] = var32;
                  }

                  float var33 = var6 ? easeOutCubic(var32) : var32;
                  this.renderer.drawRoundedRect(this.settingsPanelX + 210, var14 + 2, 26, 14, 7, GuiRenderer.blendColors(-12632250, -770210, var33));
                  this.renderer.drawCircle(this.settingsPanelX + 212 + Math.round(12.0F * var33), var14 + 4, 10, -1);
                  break;
               case NUMBER:
                  int var24 = ((Number)var13.valueGetter.get()).intValue();
                  String var26 = var13.step == 1.0
                     ? Integer.toString(var24)
                     : String.format(Locale.ROOT, "%.2f", var24 * var13.step).replaceAll("0+$", "").replaceAll("\\.$", "");
                  this.renderer
                     .drawText(
                        var26,
                        this.settingsPanelX + 236 - this.renderer.getTextWidth(var26, 10, true),
                        GuiRenderer.centerBaselineY(var14, 18, 10),
                        10,
                        -770210,
                        true
                     );
                  float var28 = var13.max == var13.min ? 0.0F : (float)(var24 - var13.min) / (var13.max - var13.min);
                  var28 = Math.clamp(var28, 0.0F, 1.0F);
                  this.renderer.drawRoundedRect(this.settingsPanelX + 14, var14 + 29, 222, 4, 2, -14211286);
                  this.renderer.drawRoundedRect(this.settingsPanelX + 14, var14 + 29, Math.round(222.0F * var28), 4, 2, -770210);
                  int var31 = this.settingsPanelX + 14 + Math.round(222.0F * var28);
                  this.renderer.drawCircle(var31 - 5, var14 + 26, 10, -770210);
                  this.renderer.drawCircle(var31 - 3, var14 + 28, 6, -1);
                  break;
               case MODE:
                  String[] var23 = var13.options;
                  if (var23 == null || var23.length == 0) {
                     break;
                  }

                  int var17 = Math.clamp((long)(((Number)var13.valueGetter.get()).intValue() - var13.min), 0, var23.length - 1);
                  int var18 = var23.length <= 3 ? var23.length : 1;
                  int var19 = (222 - (var18 - 1) * 4) / var18;
                  int var20 = 0;

                  for (; var20 < var18; var20++) {
                     boolean var21 = var18 == 1 || var20 == var17;
                     int var22 = this.settingsPanelX + 14 + var20 * (var19 + 4);
                     this.renderer.drawRoundedRect(var22, var14 + 20, var19, 23, 6, var21 ? 653541214 : 150994943);
                     this.renderer.drawRoundedRectBorder(var22, var14 + 20, var19, 23, 6, var21 ? 1727283038 : 352321535);
                     if (var18 == 1) {
                        this.renderer
                           .drawTextTruncated(var23[var17], var22 + 7, GuiRenderer.centerBaselineY(var14 + 20, 23, 10), 10, -298619, var19 - 23, false);
                     } else {
                        this.renderer.drawTextCentered(var23[var20], var22, var14 + 20, var19, 23, 10, var21 ? -298619 : -9342598, false);
                     }
                  }

                  if (var18 == 1) {
                     this.renderer.drawCategoryIcon(ModuleCategory.CHECKMARK, this.settingsPanelX + 221, var14 + 27, 9, -9342598);
                  }
                  break;
               case KEYBIND:
                  boolean var16 = this.listeningSetting == var13;
                  this.renderer.drawRoundedRect(this.settingsPanelX + 14, var14 + 20, 222, 23, 6, 184549375);
                  if (var16) {
                     this.renderer.drawRoundedRectBorder(this.settingsPanelX + 14, var14 + 20, 222, 23, 6, -770210);
                  }

                  this.renderer
                     .drawTextTruncated(
                        var16 ? "[ PRESS KEY ]" : this.getKeyDisplayName(((Number)var13.valueGetter.get()).intValue()),
                        this.settingsPanelX + 23,
                        GuiRenderer.centerBaselineY(var14 + 20, 23, 10),
                        10,
                        var16 ? GuiRenderer.withAlpha(-770210, var10) : -1776409,
                        204,
                        false
                     );
            }
         }
      }

      this.renderer.context.disableScissor();
      this.drawScrollbar(this.settingsPanelX + 242, 116, 228, this.settingsScrollMax, this.settingsScroll);
      this.renderer.context.fill(this.settingsPanelX + 14, 361, 222, 1, 268435455);
      this.renderer
         .drawTextVerticallyCentered(
            "Reset", this.settingsPanelX + 14, 369, 22, 10, Rect.isInside(var1, var3, this.settingsPanelX + 12, 369.0, 65.0, 22.0) ? -1776409 : -9342598, false
         );
      this.renderer
         .drawRoundedRect(
            this.settingsPanelX + 187, 369, 49, 22, 6, Rect.isInside(var1, var3, this.settingsPanelX + 187, 369.0, 49.0, 22.0) ? -770210 : 653541214
         );
      this.renderer.drawTextCentered("Done", this.settingsPanelX + 187, 369, 49, 22, 10, -1, false);
      this.renderer.context.setOpacity(var8);
   }

   private void drawProfilesPage(double var1, double var3) {
      int var5 = this.panelRect.contentLeft();
      int var6 = this.panelRect.contentWidth();
      this.renderer.drawTextVerticallyCentered("Config Profiles", var5, 16, 24, 14, -1, true);
      String var7 = this.profileActions.profiles.size() + " Saved";
      int var8 = var5 + this.renderer.getTextWidth("Config Profiles", 14, true) + 9;
      this.renderer.drawRoundedRect(var8, 17, this.renderer.getTextWidth(var7, 10, false) + 12, 20, 5, 653541214);
      this.renderer.drawTextCentered(var7, var8, 17, this.renderer.getTextWidth(var7, 10, false) + 12, 20, 10, -298619, false);
      this.profileNameField.render(this.renderer, var5, 55, var6 - 88, "Profile name...");
      this.renderer.drawRoundedRect(588, 55, 76, 25, 7, -770210);
      this.renderer.drawTextCentered("+ Create", 588, 55, 76, 25, 11, -1, true);
      int var9 = (var6 - 10) / 2;
      this.renderer.context.enableScissor(var5, 94, var6, 236);

      for (int var10 = 0; var10 < this.profileActions.profiles.size(); var10++) {
         ProfileActions.ProfileInfo var11 = this.profileActions.profiles.get(var10);
         int var12 = var5 + var10 % 2 * (var9 + 10);
         int var13 = 94 + var10 / 2 * 98 - Math.round(this.profileScroll);
         if (var13 + 88 >= 94 && var13 <= 330) {
            this.drawPressBounce(var11.name(), var12, var13, var9, 88);
            boolean var14 = this.profileActions.activeProfile.equals(var11.name());
            this.renderer.drawRoundedRect(var12, var13, var9, 88, 12, var14 ? 16777215 : 100663295);
            if (var14) {
               this.renderer.drawRoundedShadow(var12, var13, var9, 88, 12, 1.0F);
            }

            this.renderer
               .drawRoundedRectBorder(
                  var12, var13, var9, 88, 12, var14 ? 1945386846 : (this.profileActions.selectedProfile.equals(var11.name()) ? 1090519039 : 352321535)
               );
            this.renderer.drawTextTruncated(var11.name(), var12 + 12, var13 + 13, 12, -1, var9 - 69, true);
            this.renderer.drawText(var14 ? "ACTIVE" : "LOAD", var12 + var9 - 47, var13 + 16, 9, var14 ? -770210 : -9342598, true);
            this.renderer.drawText("Local profile", var12 + 12, var13 + 33, 10, -9342598, false);
            this.renderer.context.fill(var12 + 12, var13 + 56, var9 - 24, 1, 184549375);
            this.renderer.drawText(var11.modifiedAt(), var12 + 12, var13 + 68, 9, -9342598, false);
            this.renderer
               .drawText(
                  this.profileActions.pendingDelete.equals(var11.name()) ? "Sure?" : "Delete",
                  var12 + var9 - 43,
                  var13 + 68,
                  9,
                  this.profileActions.pendingDelete.equals(var11.name()) ? -770210 : -9342598,
                  false
               );
            this.renderer.context.popMatrix();
         }
      }

      this.renderer.context.disableScissor();
      int var15 = Math.max(0, (this.profileActions.profiles.size() + 1) / 2 * 98 - 10 - 236);
      this.profileScrollTarget = Math.clamp(this.profileScrollTarget, 0.0F, (float)var15);
      this.drawScrollbar(663, 94, 236, var15, this.profileScroll);

      for (int var16 = 0; var16 < 3; var16++) {
         int var17 = var5 + var16 * 78;
         this.renderer.drawRoundedRect(var17, 342, 70, 22, 6, 184549375);
         this.renderer
            .drawTextCentered(
               new String[]{"Update", "Rename", "Copy"}[var16],
               var17,
               342,
               70,
               22,
               10,
               this.profileActions.selectedProfile.isBlank() ? -9342598 : -6184534,
               false
            );
      }

      this.renderer.drawTextTruncated(this.profileActions.busy ? "Working..." : this.profileActions.statusMessage, var5, 372, 10, -6184534, var6, false);
      this.renderer.drawText("Import Clipboard", var5, 394, 9, -9342598, false);
      this.renderer.drawText("Export JSON", var5 + 112, 394, 9, -9342598, false);
      this.renderer.drawText("Local profiles", 589, 394, 9, -9342598, false);
   }

   private String getKeyDisplayName(int var1) {
      return this.keyNameCache.computeIfAbsent(var1, var1x -> {
         if (var1x < 0) {
            return "NONE";
         } else if (var1x <= 7) {
            return "MOUSE " + (var1x + 1);
         } else if (var1x >= 290 && var1x <= 314) {
            return "F" + (var1x - 289);
         } else {
            String var2 = this.getKeyName(var1x);
            if (var2 != null && !var2.isBlank()) {
               return var2.toUpperCase(Locale.ROOT);
            } else {
               return switch (var1x) {
                  case 32 -> "SPACE";
                  case 256 -> "ESC";
                  case 257 -> "ENTER";
                  case 258 -> "TAB";
                  case 259 -> "BACKSPACE";
                  case 261 -> "DELETE";
                  case 340 -> "LSHIFT";
                  case 341 -> "LCTRL";
                  case 342 -> "LALT";
                  case 344 -> "RSHIFT";
                  case 345 -> "RCTRL";
                  default -> "KEY " + var1x;
               };
            }
         }
      });
   }

   private void toggleAnimations() {
      MacroConfig var1 = MacroConfig.get();
      if (var1 != null) {
         var1.modernGuiAnimations = !var1.modernGuiAnimations;
         var1.save();
         if (!var1.modernGuiAnimations) {
            this.openProgress = this.closing ? 0.0F : 1.0F;
            this.sidebarWidthProgress = 1.0F;
            this.sidebarWidth = this.sidebarExpanded ? 178.0F : 56.0F;
            this.indicatorProgress = 1.0F;
            this.indicatorY = this.indicatorTo;
            this.settingsPanelProgress = this.selectedModule == null ? 0.0F : 1.0F;
            this.activeCountAnim = (float)this.moduleList.getActiveModuleCount();

            for (int var2 = 0; var2 < this.allModules.size(); var2++) {
               this.moduleToggleAnim[var2] = this.allModules.get(var2).isEnabled() ? 1.0F : 0.0F;
               this.moduleGlowAnim[var2] = 1.0F;
               this.moduleRevealAnim[var2] = 1.0F;
            }

            for (Entry<ModuleRegistry.Setting, Integer> var3 : this.settingIndex.entrySet()) {
               this.settingToggleAnim[var3.getValue()] = Boolean.TRUE.equals(((ModuleRegistry.Setting)var3.getKey()).valueGetter.get()) ? 1.0F : 0.0F;
            }
         }
      }
   }

   private void applyCapturedKey(int var1) {
      if (this.listeningModule != null) {
         this.listeningModule.keySetter.accept(var1);
      }

      if (this.listeningSetting != null) {
         this.listeningSetting.valueSetter.accept(var1);
      }

      this.clearPendingInputs();
      this.saveConfigChanges();
   }

   @Override
   public boolean onMouseClick(int var1, int var2, int var3) {
      if (this.panelRect != null && !this.closing) {
         double var4 = this.panelRect.snapGridX(var1);
         double var6 = this.panelRect.snapGridY(var2);
         if (this.listeningModule == null && this.listeningSetting == null) {
            if (this.settingsModule != null) {
               if (this.selectedModule == null) {
                  return true;
               } else if (!Rect.isInside(var4, var6, this.settingsPanelX, 12.0, 250.0, 386.0)) {
                  this.selectedModule = null;
                  this.clearPendingInputs();
                  return true;
               } else {
                  return this.handleSettingsClick(var4, var6, var3);
               }
            } else if (var3 != 0 && var3 != 1) {
               return false;
            } else if (var3 == 0 && Rect.isInside(var4, var6, 12.0, 14.0, 32.0, 32.0)) {
               this.sidebarExpanded = !this.sidebarExpanded;
               return true;
            } else if (var3 == 0 && this.sidebarWidth > 120.0F && Rect.isInside(var4, var6, 145.0, 14.0, 25.0, 32.0)) {
               this.sidebarExpanded = false;
               return true;
            } else {
               int var8 = 62 + Math.max(0, (250 - this.categories.size() * 40) / 2);
               if (var3 == 0 && var4 < this.sidebarWidth) {
                  for (int var18 = 0; var18 < this.categories.size(); var18++) {
                     if (Rect.isInside(var4, var6, 10.0, var8 + var18 * 40, this.sidebarWidth - 20.0F, 36.0)) {
                        this.selectCategory(this.categories.get(var18));
                        return true;
                     }
                  }

                  if (Rect.isInside(var4, var6, 10.0, 323.0, this.sidebarWidth - 20.0F, 34.0)) {
                     this.selectCategory("Configs");
                     return true;
                  } else {
                     return true;
                  }
               } else if (this.selectedCategory.equals("Configs")) {
                  return this.handleProfilesClick(var4, var6, var3);
               } else {
                  String var9 = this.searchField.text.strip().isEmpty() ? this.selectedCategory : "Search";
                  int var10 = this.panelRect.contentLeft() + this.renderer.getTextWidth(var9, 14, true) + 8;
                  int var11 = var10 + 34;
                  int var12 = Math.min(Math.round(this.searchWidth), Math.max(88, 664 - var11 - 94));
                  this.searchField.focused = var3 == 0 && Rect.isInside(var4, var6, 664 - var12, 16.0, var12, 25.0);
                  this.syncTextFieldFocus();
                  if (this.searchField.focused) {
                     return true;
                  } else if (var3 == 0 && Rect.isInside(var4, var6, var11, 16.0, 81.0, 24.0)) {
                     this.activeOnly = var4 >= var11 + 38;
                     this.moduleScrollTarget = 0.0F;
                     this.refreshModules();
                     return true;
                  } else if (var3 == 0 && Rect.isInside(var4, var6, 456.0, 382.0, 78.0, 22.0)) {
                     this.toggleAnimations();
                     return true;
                  } else if (var3 == 0 && Rect.isInside(var4, var6, 538.0, 382.0, 22.0, 22.0)) {
                     this.particles.mode = (this.particles.mode + 1) % 3;
                     return true;
                  } else if (var3 == 0 && Rect.isInside(var4, var6, 564.0, 380.0, 100.0, 26.0)) {
                     this.draggingScale = true;
                     this.dragStartX = var4;
                     this.dragStartScale = this.guiScale;
                     if (var4 >= 568.0 && var4 <= 628.0) {
                        float var19 = (float)Math.clamp((var4 - 572.0) / 52.0, 0.0, 1.0);
                        this.guiScale = Math.clamp(Math.round((0.6F + var19 * 0.8F) * 20.0F) / 20.0F, 0.6F, 1.4F);
                        if (MacroConfig.get() != null) {
                           MacroConfig.get().modernGuiScale = this.guiScale;
                           MacroConfig.get().save();
                        }
                     }

                     return true;
                  } else if (!Rect.isInside(var4, var6, this.panelRect.contentLeft(), 64.0, this.panelRect.contentWidth(), 302.0)) {
                     return false;
                  } else {
                     int var13 = this.panelRect.cardWidth();

                     for (int var14 = 0; var14 < this.filteredModules.size(); var14++) {
                        int var15 = this.panelRect.contentLeft() + var14 % 3 * (var13 + 10);
                        int var16 = 64 + var14 / 3 * 84 - Math.round(this.moduleScroll);
                        if (Rect.isInside(var4, var6, var15, var16, var13, 74.0)) {
                           ModuleRegistry.Module var17 = this.filteredModules.get(var14);
                           if (var3 != 1 && !Rect.isInside(var4, var6, var15 + var13 - 59, var16 + 49, 59.0, 25.0)) {
                              if (Rect.isInside(var4, var6, var15 + 10, var16 + 50, Math.max(24, var13 - 70), 20.0)) {
                                 this.listeningModule = var17;
                                 return true;
                              }

                              this.pressBounceKey = var17;
                              this.pressBounceStart = System.nanoTime();
                              var17.toggle();
                              this.saveConfigChanges();
                              return true;
                           }

                           this.openModuleSettings(var17);
                           return true;
                        }
                     }

                     return false;
                  }
               }
            }
         } else {
            this.applyCapturedKey(var3);
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean handleSettingsClick(double var1, double var3, int var5) {
      if (var5 != 0 && var5 != 1) {
         return true;
      } else if (!Rect.isInside(var1, var3, this.settingsPanelX + 215, 20.0, 27.0, 28.0)
         && !Rect.isInside(var1, var3, this.settingsPanelX + 187, 369.0, 49.0, 22.0)) {
         if (Rect.isInside(var1, var3, this.settingsPanelX + 12, 22.0, 24.0, 28.0)) {
            this.selectedModule.toggle();
            this.saveConfigChanges();
            return true;
         } else if (Rect.isInside(var1, var3, this.settingsPanelX + 105, 73.0, 131.0, 25.0)) {
            this.listeningModule = this.selectedModule;
            return true;
         } else if (Rect.isInside(var1, var3, this.settingsPanelX + 12, 369.0, 65.0, 22.0)) {
            this.moduleList.resetToDefaults(this.selectedModule);
            this.saveConfigChanges();
            return true;
         } else if (!Rect.isInside(var1, var3, this.settingsPanelX + 12, 116.0, 226.0, 228.0)) {
            return true;
         } else {
            for (ModuleRegistry.Setting var7 : this.selectedModule.settings) {
               int var8 = this.getSettingY(var7);
               int var9 = GuiModuleList.getSettingHeight(var7);
               if (Rect.isInside(var1, var3, this.settingsPanelX + 14, var8, 222.0, var9)) {
                  switch (var7.type) {
                     case BOOLEAN:
                        var7.valueSetter.accept(!(Boolean)var7.valueGetter.get());
                        break;
                     case NUMBER:
                        this.draggingSetting = var7;
                        this.updateSliderFromMouse(var1);
                        break;
                     case MODE:
                        if (var3 < var8 + 18) {
                           return true;
                        }

                        int var10 = var7.options == null ? 0 : var7.options.length;
                        if (var10 == 0) {
                           return true;
                        }

                        int var11 = ((Number)var7.valueGetter.get()).intValue() - var7.min;
                        int var12 = var10 <= 3
                           ? Math.clamp((long)((int)(var1 - this.settingsPanelX - 14.0) / ((222 - (var10 - 1) * 4) / var10 + 4)), 0, var10 - 1)
                           : Math.floorMod(var11 + (var5 == 1 ? -1 : 1), var10);
                        var7.valueSetter.accept(var12 + var7.min);
                        break;
                     case KEYBIND:
                        this.listeningSetting = var7;
                        this.listeningModule = null;
                  }

                  this.saveConfigChanges();
                  return true;
               }
            }

            return true;
         }
      } else {
         this.selectedModule = null;
         this.clearPendingInputs();
         return true;
      }
   }

   private void updateSliderFromMouse(double var1) {
      if (this.draggingSetting != null) {
         double var3 = Math.clamp((var1 - this.settingsPanelX - 14.0) / 222.0, 0.0, 1.0);
         int var5 = this.draggingSetting.min + (int)Math.round(var3 * (this.draggingSetting.max - this.draggingSetting.min));
         if (((Number)this.draggingSetting.valueGetter.get()).intValue() != var5) {
            this.draggingSetting.valueSetter.accept(var5);
            this.profileActions.activeProfile = "";
         }
      }
   }

   private boolean handleProfilesClick(double var1, double var3, int var5) {
      if (var5 != 0) {
         return true;
      } else {
         int var6 = this.panelRect.contentLeft();
         int var7 = this.panelRect.contentWidth();
         this.profileNameField.focused = Rect.isInside(var1, var3, var6, 55.0, var7 - 88, 25.0);
         this.syncTextFieldFocus();
         if (this.profileNameField.focused) {
            return true;
         } else if (this.profileActions.busy) {
            return true;
         } else if (Rect.isInside(var1, var3, 588.0, 55.0, 76.0, 25.0)) {
            this.profileActions.createProfile(this.profileNameField.text);
            return true;
         } else {
            if (Rect.isInside(var1, var3, var6, 94.0, var7, 236.0)) {
               int var8 = (var7 - 10) / 2;

               for (int var9 = 0; var9 < this.profileActions.profiles.size(); var9++) {
                  int var10 = var6 + var9 % 2 * (var8 + 10);
                  int var11 = 94 + var9 / 2 * 98 - Math.round(this.profileScroll);
                  if (Rect.isInside(var1, var3, var10, var11, var8, 88.0)) {
                     String var12 = this.profileActions.profiles.get(var9).name();
                     this.profileActions.selectedProfile = var12;
                     if (Rect.isInside(var1, var3, var10 + var8 - 51, var11 + 58, 51.0, 30.0)) {
                        this.profileActions.deleteProfile(var12);
                     } else {
                        this.pressBounceKey = var12;
                        this.pressBounceStart = System.nanoTime();
                        this.profileNameField.setText(var12);
                        this.profileActions.loadProfile(var12);
                        this.needsRefresh = true;
                     }

                     return true;
                  }
               }
            }

            if (Rect.isInside(var1, var3, var6, 342.0, 70.0, 22.0)) {
               this.profileActions.updateProfile();
               return true;
            } else if (Rect.isInside(var1, var3, var6 + 78, 342.0, 70.0, 22.0)) {
               this.profileActions.renameProfile(this.profileNameField.text);
               return true;
            } else if (Rect.isInside(var1, var3, var6 + 156, 342.0, 70.0, 22.0)) {
               this.profileActions.copyProfile(this.profileNameField.text);
               return true;
            } else if (Rect.isInside(var1, var3, var6, 386.0, 104.0, 20.0)) {
               this.profileActions.importJson(this.renderer.context.getClipboard());
               return true;
            } else if (Rect.isInside(var1, var3, var6 + 112, 386.0, 90.0, 20.0)) {
               this.renderer.context.setClipboard(ProfileManager.toJson(MacroConfig.get()));
               this.profileActions.statusMessage = "Exported native JSON to clipboard.";
               return true;
            } else {
               return true;
            }
         }
      }
   }

   @Override
   public boolean onMouseRelease(int var1, int var2, int var3) {
      if (this.draggingScale) {
         this.draggingScale = false;
         if (MacroConfig.get() != null) {
            MacroConfig.get().modernGuiScale = this.guiScale;
            MacroConfig.get().save();
         }

         return true;
      } else if (this.draggingSetting == null) {
         return false;
      } else {
         this.draggingSetting = null;
         this.saveConfigChanges();
         return true;
      }
   }

   @Override
   public boolean onMouseDrag(int var1, int var2, int var3, double var4, double var6) {
      if (!this.draggingScale) {
         if (this.panelRect != null && this.draggingSetting != null) {
            this.updateSliderFromMouse(this.panelRect.snapGridX(var1));
            return true;
         } else {
            return false;
         }
      } else {
         if (this.panelRect != null) {
            double var8 = this.panelRect.snapGridX(var1);
            float var10;
            if (this.dragStartX >= 568.0 && this.dragStartX <= 628.0) {
               float var13 = (float)Math.clamp((var8 - 572.0) / 52.0, 0.0, 1.0);
               var10 = Math.clamp(Math.round((0.6F + var13 * 0.8F) * 20.0F) / 20.0F, 0.6F, 1.4F);
            } else {
               float var11 = (float)(var8 - this.dragStartX) * 0.005F;
               float var12 = this.dragStartScale + var11;
               var10 = Math.clamp(Math.round(var12 * 20.0F) / 20.0F, 0.6F, 1.4F);
            }

            if (var10 != this.guiScale) {
               this.guiScale = var10;
               if (MacroConfig.get() != null) {
                  MacroConfig.get().modernGuiScale = this.guiScale;
                  MacroConfig.get().save();
               }
            }
         }

         return true;
      }
   }

   @Override
   public boolean onMouseScroll(int var1, int var2, double var3, double var5) {
      if (this.panelRect == null) {
         return false;
      } else {
         double var7 = this.panelRect.snapGridX(var1);
         double var9 = this.panelRect.snapGridY(var2);
         double var11 = Math.abs(var5) > 0.01 ? var5 : var3;
         if (Rect.isInside(var7, var9, 564.0, 380.0, 100.0, 26.0)) {
            float var14 = var11 > 0.0 ? 0.05F : -0.05F;
            this.guiScale = Math.clamp(Math.round((this.guiScale + var14) * 20.0F) / 20.0F, 0.6F, 1.4F);
            if (MacroConfig.get() != null) {
               MacroConfig.get().modernGuiScale = this.guiScale;
               MacroConfig.get().save();
            }

            return true;
         } else if (this.selectedModule != null) {
            if (Rect.isInside(var7, var9, this.settingsPanelX, 116.0, 250.0, 228.0)) {
               this.settingsScrollTarget = (float)Math.clamp(this.settingsScrollTarget - var11 * 30.0, 0.0, (double)this.settingsScrollMax);
            }

            return true;
         } else if (this.selectedCategory.equals("Configs")) {
            int var13 = Math.max(0, (this.profileActions.profiles.size() + 1) / 2 * 98 - 10 - 236);
            this.profileScrollTarget = (float)Math.clamp(this.profileScrollTarget - var11 * 35.0, 0.0, (double)var13);
            return true;
         } else if (Rect.isInside(var7, var9, this.panelRect.contentLeft(), 64.0, this.panelRect.contentWidth(), 302.0)) {
            this.moduleScrollTarget = (float)Math.clamp(this.moduleScrollTarget - var11 * 35.0, 0.0, (double)this.moduleScrollMax);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean onKeyPress(int var1, int var2, int var3) {
      if (this.listeningModule == null && this.listeningSetting == null) {
         if (var1 == 256) {
            if (!this.profileActions.pendingDelete.isEmpty()) {
               this.profileActions.pendingDelete = "";
               this.profileActions.statusMessage = "Delete cancelled.";
               return true;
            } else if (this.searchField.focused || this.profileNameField.focused) {
               this.searchField.focused = this.profileNameField.focused = false;
               this.syncTextFieldFocus();
               return true;
            } else if (!this.searchField.text.isEmpty()) {
               this.searchField.setText("");
               this.needsRefresh = true;
               return true;
            } else if (this.selectedModule != null) {
               this.selectedModule = null;
               this.clearPendingInputs();
               return true;
            } else {
               this.requestClose();
               return true;
            }
         } else if (var1 == 70 && (var3 & 2) != 0 && !this.selectedCategory.equals("Configs")) {
            this.searchField.focused = true;
            this.syncTextFieldFocus();
            return true;
         } else if (this.profileNameField.focused && var1 == 257) {
            this.profileActions.createProfile(this.profileNameField.text);
            return true;
         } else {
            boolean var4 = this.renderer != null
               && (this.searchField.keyPressed(var1, var3, this.renderer.context) || this.profileNameField.keyPressed(var1, var3, this.renderer.context));
            if (var4) {
               this.moduleScrollTarget = 0.0F;
               this.needsRefresh = true;
            }

            return var4;
         }
      } else {
         this.applyCapturedKey(var1 != 256 && var1 != 261 && var1 != 259 ? var1 : -1);
         return true;
      }
   }

   @Override
   public boolean onCharTyped(char var1) {
      boolean var2 = this.searchField.charTyped(var1) || this.profileNameField.charTyped(var1);
      if (var2) {
         this.moduleScrollTarget = 0.0F;
         this.needsRefresh = true;
      }

      return var2;
   }
}
