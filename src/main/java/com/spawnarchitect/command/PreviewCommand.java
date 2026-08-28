package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.template.SpawnTemplate;
import com.spawnarchitect.template.TemplateRegistry;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PreviewCommand implements CommandExecutor {
    private final SpawnArchitect plugin;
    public PreviewCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if (!(sender instanceof Player)) { sender.sendMessage("Players only"); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
        if(args.length==0 || args[0].equalsIgnoreCase("help")){
            p.sendMessage(ChatColor.YELLOW+"/spawnpreview <template> [rotate:0|90|180|270] [mirror] - ghost preview (only you see)");
            p.sendMessage(ChatColor.YELLOW+"/spawnpreview confirm - build previewed template");
            p.sendMessage(ChatColor.YELLOW+"/spawnpreview cancel - hide preview");
            p.sendMessage(ChatColor.GRAY+"Templates: "+String.join(", ", TemplateRegistry.getIds()));
            return true;
        }
        if(args[0].equalsIgnoreCase("cancel")||args[0].equalsIgnoreCase("clear")){
            plugin.getPreviewManager().clearPreview(p);
            return true;
        }
        if(args[0].equalsIgnoreCase("confirm")){
            var sess=plugin.getPreviewManager().getPreview(p);
            if(sess==null){ p.sendMessage(ChatColor.RED+"No preview active. Use /spawnpreview <template>"); return true; }
            SpawnTemplate t=TemplateRegistry.get(sess.template);
            if(t!=null){
                int size=plugin.getConfigManager().getTemplateSize(t.getId());
                int height=plugin.getConfigManager().getTemplateHeight(t.getId());
                String terrain=plugin.getConfigManager().getTerrain(t.getId());
                SpawnTemplate.BuildContext ctx=new SpawnTemplate.BuildContext(false, terrain, size, height);
                // apply rotation context if needed
                plugin.getPreviewManager().clearPreview(p);
                com.spawnarchitect.util.BlockUtil.setRotationContext(sess.center.getBlockX(), sess.center.getBlockZ(), sess.rotation, false,false);
                t.build(sess.center, ctx);
                com.spawnarchitect.util.BlockUtil.clearRotationContext();
                Location spawnLoc=new Location(sess.center.getWorld(), sess.center.getX()+0.5, sess.center.getY()+2, sess.center.getZ()+0.5);
                plugin.getSpawnManager().setSpawn(spawnLoc);
                p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Preview built: "+t.getDisplayName());
            }
            return true;
        }
        String id=args[0];
        SpawnTemplate t=TemplateRegistry.get(id);
        if(t==null){ p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.RED+"Template not found: "+id); return true; }
        int rot=0;
        for(String a: args) if(a.startsWith("rotate:")) try{ rot=Integer.parseInt(a.split(":")[1]); }catch(Exception ignored){}
        Location center=new Location(p.getWorld(), p.getLocation().getBlockX(), p.getLocation().getBlockY(), p.getLocation().getBlockZ());
        plugin.getPreviewManager().showPreview(p,t,center,rot);
        return true;
    }
}
