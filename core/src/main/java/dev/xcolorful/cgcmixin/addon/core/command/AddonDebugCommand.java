package dev.xcolorful.cgcmixin.addon.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.event.ServerEvent;
import dev.xcolorful.cgcmixin.addon.core.feature.slideshoot.SlideShootService;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

    @NeedHumanReview(todo = "所有指令都改用CGC封装的dev.xcolorful.customgun.core.api.minecraft.command")
    @PureAiGenerated
public final class AddonDebugCommand {

    private AddonDebugCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cgcmaddon")
                .then(Commands.literal("debug")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("status")
                                .executes(AddonDebugCommand::status))
                        .then(Commands.literal("sync")
                                .executes(AddonDebugCommand::sync))
                        .then(Commands.literal("slide")
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(AddonDebugCommand::slide)))
                        .then(Commands.literal("give-ammo")
                                .then(Commands.argument("ammo", ResourceLocationArgument.id())
                                        .executes(context -> giveAmmo(context, 64))
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
                                                .executes(context -> giveAmmo(context,
                                                        IntegerArgumentType.getInteger(context, "count"))))))
                        .then(Commands.literal("give-ammo-box")
                                .then(Commands.argument("ammo", ResourceLocationArgument.id())
                                        .executes(context -> giveAmmoBox(context, 64, 0, false))
                                        .then(Commands.argument("count", IntegerArgumentType.integer(0, 1000000))
                                                .executes(context -> giveAmmoBox(context,
                                                        IntegerArgumentType.getInteger(context, "count"), 0, false))
                                                .then(Commands.argument("level", IntegerArgumentType.integer(0, 10))
                                                        .executes(context -> giveAmmoBox(context,
                                                                IntegerArgumentType.getInteger(context, "count"),
                                                                IntegerArgumentType.getInteger(context, "level"), false))
                                                        .then(Commands.argument("infinite", BoolArgumentType.bool())
                                                                .executes(context -> giveAmmoBox(context,
                                                                        IntegerArgumentType.getInteger(context, "count"),
                                                                        IntegerArgumentType.getInteger(context, "level"),
                                                                        BoolArgumentType.getBool(context, "infinite"))))))))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int status(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String message = "cgcmaddon status"
                + " config{fastSwap=" + CgcmConfig.enableFastSwapGun()
                + ", shootWhileReloading=" + CgcmConfig.enableShootWhileReloading()
                + ", containerReader=" + CgcmConfig.enableContainerReader()
                + ", scanRadius=" + CgcmConfig.containerScanRadius() + "}"
                + " rule{liberateAttachment="
                + source.getServer().getGameRules().getBoolean(RuleRegistry.LIBERATE_ATTACHMENT) + "}"
                + " compat{curios=" + CuriosCompat.isUsable()
                + ", sophisticatedBackpacks=" + SophisticatedBackpacksCompat.isUsable()
                + ", createStorage=" + CreateStorageCompat.isUsable() + "}"
                + " player{slide=" + player.getTags().contains(SlideShootService.SLIDE_TAG) + "}";
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int sync(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerEvent.sendServerConfig(player);
        String message = "cgcmaddon config sync sent to " + player.getGameProfile().getName();
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int slide(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        if (enabled) {
            player.getTags().add(SlideShootService.SLIDE_TAG);
        } else {
            player.getTags().remove(SlideShootService.SLIDE_TAG);
        }
        String message = "cgcmaddon slide tag " + (enabled ? "enabled" : "disabled")
                + " for " + player.getGameProfile().getName();
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int giveAmmo(CommandContext<CommandSourceStack> context, int count)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ResourceLocation ammoId = ResourceLocationArgument.getId(context, "ammo");
        if (ResourceApi.getAmmoIndexInstance(ammoId) == null) {
            source.sendFailure(Component.literal("cgcmaddon unknown ammo: " + ammoId));
            return 0;
        }
        ItemStack stack = AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoId)
                .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, count)
                .build();
        giveItem(player, stack);
        String message = "cgcmaddon gave " + count + " ammo " + ammoId + " to " + player.getGameProfile().getName();
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int giveAmmoBox(CommandContext<CommandSourceStack> context,
                                   int count, int level, boolean infinite)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ResourceLocation ammoId = ResourceLocationArgument.getId(context, "ammo");
        if (ResourceApi.getAmmoIndexInstance(ammoId) == null) {
            source.sendFailure(Component.literal("cgcmaddon unknown ammo: " + ammoId));
            return 0;
        }
        ItemStack stack = new ItemStack(ModItems.AMMO_BOX.get());
        @Nullable IAmmoBox box = IAmmoBoxGetter.fromItemStack(stack);
        if (box == null) {
            source.sendFailure(Component.literal("cgcmaddon ammo box item is not IAmmoBox"));
            return 0;
        }
        box.setAmmoLocation(stack, ammoId);
        box.setAmmoCount(stack, count);
        box.setBoxLevel(stack, level);
        box.setInfiniteFeed(stack, infinite);
        giveItem(player, stack);
        String message = "cgcmaddon gave ammo box " + ammoId + " count=" + count + " level=" + level
                + " infinite=" + infinite + " to " + player.getGameProfile().getName();
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void giveItem(ServerPlayer player, ItemStack stack) {
        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
    }
}
