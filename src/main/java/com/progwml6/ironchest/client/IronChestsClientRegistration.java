package com.progwml6.ironchest.client;

import com.mojang.math.Transformation;
import com.progwml6.ironchest.IronChests;
import com.progwml6.ironchest.client.model.IronChestModel;
import com.progwml6.ironchest.client.renderer.IronChestRenderState;
import com.progwml6.ironchest.client.renderer.IronChestRenderer;
import com.progwml6.ironchest.client.renderer.special.IronChestSpecialRenderer;
import com.progwml6.ironchest.client.screen.IronChestScreen;
import com.progwml6.ironchest.common.block.IronChestsBlocks;
import com.progwml6.ironchest.common.block.entity.IronChestsBlockEntityTypes;
import com.progwml6.ironchest.common.block.regular.IronChestBlock;
import com.progwml6.ironchest.common.inventory.IronChestMenu;
import com.progwml6.ironchest.common.inventory.IronChestsMenuTypes;
import com.progwml6.ironchest.common.network.TopStacksSyncPacket;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.SpecialBlockModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterBlockModelsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Optional;
import java.util.function.Function;

@EventBusSubscriber(modid = IronChests.MODID, value = Dist.CLIENT)
public class IronChestsClientRegistration {

  public static final ModelLayerLocation IRON_CHEST = new ModelLayerLocation(IronChests.prefix("iron_chest"), "main");

  @SubscribeEvent
  public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(IRON_CHEST, IronChestModel::createLayerDefinition);
  }

  /** Menu screens, block entity renderers and special model renderers are client registries on 26.4. */
  @SubscribeEvent
  public static void registerClientRegistries(RegisterEvent event) {
    event.register(ClientRegistries.MENU_SCREEN, helper -> {
      screen(helper, IronChestsMenuTypes.IRON_CHEST.get());
      screen(helper, IronChestsMenuTypes.GOLD_CHEST.get());
      screen(helper, IronChestsMenuTypes.DIAMOND_CHEST.get());
      screen(helper, IronChestsMenuTypes.CRYSTAL_CHEST.get());
      screen(helper, IronChestsMenuTypes.COPPER_CHEST.get());
      screen(helper, IronChestsMenuTypes.OBSIDIAN_CHEST.get());
      screen(helper, IronChestsMenuTypes.DIRT_CHEST.get());
    });

    event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
      renderer(helper, IronChestsBlockEntityTypes.IRON_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.GOLD_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.DIAMOND_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.COPPER_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.CRYSTAL_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.OBSIDIAN_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.DIRT_CHEST.get());

      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_IRON_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_GOLD_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_DIAMOND_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_COPPER_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_CRYSTAL_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_OBSIDIAN_CHEST.get());
      renderer(helper, IronChestsBlockEntityTypes.TRAPPED_DIRT_CHEST.get());
    });

    event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
      helper -> helper.register(IronChests.prefix("iron_chest"), IronChestSpecialRenderer.Unbaked.MAP_CODEC));
  }

  // Registries refuse a value twice, and a method reference is one shared object, so each type gets its own instance
  private static void screen(RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> helper, MenuType<IronChestMenu> type) {
    helper.register(BuiltInRegistries.MENU.getKey(type), new ChestScreenConstructor());
  }

  private static <T extends BlockEntity & LidBlockEntity> void renderer(RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper, BlockEntityType<? extends T> type) {
    helper.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), new ChestRendererProvider<T>());
  }

  private static final class ChestScreenConstructor implements MenuScreens.ScreenConstructor<IronChestMenu, IronChestScreen> {
    @Override
    public IronChestScreen create(IronChestMenu menu, Inventory inventory, Component title) {
      return new IronChestScreen(menu, inventory, title);
    }
  }

  private static final class ChestRendererProvider<T extends BlockEntity & LidBlockEntity> implements BlockEntityRendererProvider<T, IronChestRenderState> {
    @Override
    public BlockEntityRenderer<T, IronChestRenderState> create(BlockEntityRendererProvider.Context context) {
      return new IronChestRenderer<>(context);
    }
  }

  @SubscribeEvent
  public static void registerSpecialBlockRenderers(RegisterBlockModelsEvent event) {
    event.register(createChest(IronChestSpecialRenderer.IRON_CHEST_TEXTURE), IronChestsBlocks.IRON_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_IRON_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_IRON_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.GOLD_CHEST_TEXTURE), IronChestsBlocks.GOLD_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_GOLD_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_GOLD_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.DIAMOND_CHEST_TEXTURE), IronChestsBlocks.DIAMOND_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_DIAMOND_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_DIAMOND_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.COPPER_CHEST_TEXTURE), IronChestsBlocks.COPPER_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_COPPER_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_COPPER_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.CRYSTAL_CHEST_TEXTURE), IronChestsBlocks.CRYSTAL_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_CRYSTAL_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_CRYSTAL_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.OBSIDIAN_CHEST_TEXTURE), IronChestsBlocks.OBSIDIAN_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_OBSIDIAN_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_OBSIDIAN_CHEST.get());

    event.register(createChest(IronChestSpecialRenderer.DIRT_CHEST_TEXTURE), IronChestsBlocks.DIRT_CHEST.get());
    event.register(createChest(IronChestSpecialRenderer.TRAPPED_DIRT_CHEST_TEXTURE), IronChestsBlocks.TRAPPED_DIRT_CHEST.get());
  }

  public static BuiltInBlockModels.SpecialModelFactory createChest(Identifier texture) {
    return specialModelWithPropertyDispatch(IronChestBlock.FACING, facing -> createChest(texture, facing));
  }

  public static BlockModel.Unbaked createChest(Identifier texture, Direction facing) {
    return special(new IronChestSpecialRenderer.Unbaked(texture), IronChestRenderer.modelTransformation(facing));
  }

  public static <P extends Comparable<P>> BuiltInBlockModels.SpecialModelFactory specialModelWithPropertyDispatch(
    Property<P> property, Function<P, BlockModel.Unbaked> blockModel
  ) {
    return state -> {
      P value = state.getValue(property);
      return blockModel.apply(value);
    };
  }

  public static BlockModel.Unbaked special(SpecialModelRenderer.Unbaked<?> model) {
    return new SpecialBlockModelWrapper.Unbaked<>(model, Optional.empty());
  }

  public static BlockModel.Unbaked special(SpecialModelRenderer.Unbaked<?> model, Transformation transformation) {
    return new SpecialBlockModelWrapper.Unbaked<>(model, Optional.of(transformation));
  }

  @SubscribeEvent // on the mod event bus only on the physical client
  public static void register(RegisterClientPayloadHandlersEvent event) {
    event.register(
      TopStacksSyncPacket.TYPE,
      TopStacksSyncPacket::handleClient
    );
  }
}
