package dev.xcolorful.cgcmixin.addon.core.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.entity.SlideShootTag;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.event.ServerEvent;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import dev.xcolorful.customgun.core.api.minecraft.command.CommandLevel;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public final class AddonDebugCommand {

    private AddonDebugCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(CommandArg.DEBUG)
                .requires(CommandLevel.hasPermission(2))
                .then(Commands.literal(CommandArg.STATUS)
                        .executes(AddonDebugCommand::status))
                .then(Commands.literal(CommandArg.SYNC)
                        .executes(AddonDebugCommand::sync))
                .then(Commands.literal(CommandArg.SLIDE)
                        .then(Commands.argument(CommandArg.ENABLED, CommandArgument._bool())
                                .executes(AddonDebugCommand::slide)))
                .then(Commands.literal(CommandArg.GIVE_AMMO)
                        .then(Commands.argument(CommandArg.AMMO, CommandArgument._location())
                                .executes(context -> giveAmmo(context, 64))
                                .then(Commands.argument(CommandArg.COUNT, CommandArgument._int(1, 64))
                                        .executes(context -> giveAmmo(context,
                                                CommandArgument.getInteger(context, CommandArg.COUNT))))))
                .then(Commands.literal(CommandArg.GIVE_AMMO_BOX)
                        .then(Commands.argument(CommandArg.AMMO, CommandArgument._location())
                                .executes(context -> giveAmmoBox(context, 64, 0, false))
                                .then(Commands.argument(CommandArg.COUNT, CommandArgument._int(0, 1000000))
                                        .executes(context -> giveAmmoBox(context,
                                                CommandArgument.getInteger(context, CommandArg.COUNT), 0, false))
                                        .then(Commands.argument(CommandArg.LEVEL, CommandArgument._int(0, 10))
                                                .executes(context -> giveAmmoBox(context,
                                                        CommandArgument.getInteger(context, CommandArg.COUNT),
                                                        CommandArgument.getInteger(context, CommandArg.LEVEL), false))
                                                .then(Commands.argument(CommandArg.INFINITE, CommandArgument._bool())
                                                        .executes(context -> giveAmmoBox(context,
                                                                CommandArgument.getInteger(context, CommandArg.COUNT),
                                                                CommandArgument.getInteger(context, CommandArg.LEVEL),
                                                                CommandArgument.getBool(context, CommandArg.INFINITE))))))));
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
                + " player{slide=" + player.getTags().contains(SlideShootTag.SLIDE) + "}";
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
        boolean enabled = CommandArgument.getBool(context, CommandArg.ENABLED);
        if (enabled) {
            player.getTags().add(SlideShootTag.SLIDE);
        } else {
            player.getTags().remove(SlideShootTag.SLIDE);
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
        var ammoLocation = CommandArgument.getLocation(context, CommandArg.AMMO);
        if (ResourceApi.getAmmoIndexInstance(ammoLocation) == null) {
            source.sendFailure(Component.literal("cgcmaddon unknown ammo: " + ammoLocation));
            return 0;
        }
        ItemStack ammoItem = AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoLocation)
                .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, count)
                .build();
        giveItem(player, ammoItem);
        String message = "cgcmaddon gave " + count + " ammo " + ammoLocation + " to "
                + player.getGameProfile().getName();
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
        var ammoLocation = CommandArgument.getLocation(context, CommandArg.AMMO);
        if (ResourceApi.getAmmoIndexInstance(ammoLocation) == null) {
            source.sendFailure(Component.literal("cgcmaddon unknown ammo: " + ammoLocation));
            return 0;
        }
        ItemStack ammoBoxItem = new ItemStack(ModItems.AMMO_BOX.get());
        @Nullable IAmmoBox box = IAmmoBoxGetter.fromItemStack(ammoBoxItem);
        if (box == null) {
            source.sendFailure(Component.literal("cgcmaddon ammo box item is not IAmmoBox"));
            return 0;
        }
        box.setAmmoLocation(ammoBoxItem, ammoLocation);
        box.setAmmoCount(ammoBoxItem, count);
        box.setBoxLevel(ammoBoxItem, level);
        box.setInfiniteFeed(ammoBoxItem, infinite);
        giveItem(player, ammoBoxItem);
        String message = "cgcmaddon gave ammo box " + ammoLocation + " count=" + count + " level=" + level
                + " infinite=" + infinite + " to " + player.getGameProfile().getName();
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void giveItem(ServerPlayer player, ItemStack item) {
        if (!player.addItem(item)) {
            player.drop(item, false);
        }
    }
}
