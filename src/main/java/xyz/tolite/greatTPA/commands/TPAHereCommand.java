package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.RequestManager;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TPAHereCommand extends BaseCommand {

    private final RequestManager requestManager;

    public TPAHereCommand(GreatTPA plugin) {
        super(plugin);
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpahere.usage");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            messageUtil.sendMessage(player, "player-offline", args[0]);
            return true;
        }

        if (target.equals(player)) {
            messageUtil.sendMessage(player, "tpahere.self");
            return true;
        }

        // 检查冷却时间
        if (plugin.getCooldownManager().hasCooldown(player, "tpahere")) {
            long cooldown = plugin.getCooldownManager().getCooldown(player, "tpahere");
            messageUtil.sendMessage(player, "cooldown", formatTime(cooldown));
            return true;
        }

        // 检查目标玩家是否阻止了请求
        if (requestManager.isBlocked(target.getUniqueId(), player.getUniqueId())) {
            messageUtil.sendMessage(player, "tpahere.blocked");
            return true;
        }

        // 检查目标玩家是否开启了免打扰
        if (requestManager.isToggleEnabled(target.getUniqueId())) {
            messageUtil.sendMessage(player, "tpahere.toggle-enabled");
            return true;
        }

        // 创建传送请求
        TPARequest request = new TPARequest(
                player.getUniqueId(),
                target.getUniqueId(),
                TPARequest.RequestType.TPAHERE,
                System.currentTimeMillis()
        );

        if (requestManager.createRequest(request)) {
            messageUtil.sendMessage(player, "tpahere.request-sent", target.getName());

            // 发送请求消息给目标玩家（带按钮）
            String requestMsg = messageUtil.getMessage("tpahere.request-received", player.getName());
            messageUtil.sendRequestMessage(target, requestMsg, player.getName());

            // 设置冷却时间
            int cooldownTime = plugin.getConfig().getInt("command-settings.tpahere.cooldowns", 5);
            plugin.getCooldownManager().setCooldown(player, "tpahere", cooldownTime);
        } else {
            messageUtil.sendMessage(player, "tpahere.pending-request");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahere";
    }

    @Override
    public String getDescription() {
        return "请求玩家传送到你这里";
    }

    public String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        } else {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        }
    }
}