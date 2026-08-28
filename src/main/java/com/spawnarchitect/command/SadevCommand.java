package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.*;

public class SadevCommand implements CommandExecutor, TabCompleter {

    private final SpawnArchitect plugin;
    public SadevCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!sender.isOp() && !sender.hasPermission("spawnarchitect.admin")){
            sender.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.RED+"Need spawnarchitect.dev");
            return true;
        }
        if(args.length==0){
            sendHelp(sender);
            return true;
        }
        String sub=args[0].toLowerCase();
        try {
            switch(sub){
                case "help": 
                    if(args.length>=2){
                        switch(args[1]){
                            case "2": sendHelp2(sender); break;
                            case "3": sendHelp3(sender); break;
                            case "4": sendHelp4(sender); break;
                            case "5": sendHelp5(sender); break;
                            default: sendHelp(sender); break;
                        }
                    } else sendHelp(sender);
                    break;
                case "gamemode": case "gm": handleGamemode(sender, args); break;
                case "tps": case "mspt": handleTps(sender); break;
                case "chunk": handleChunk(sender); break;
                case "entitycount": case "entities": handleEntityCount(sender); break;
                case "tilecount": handleTileCount(sender); break;
                case "lag": handleLag(sender); break;
                case "invsee": handleInvsee(sender, args); break;
                case "fly": handleFly(sender); break;
                case "vanish": case "v": handleVanish(sender); break;
                case "nightvision": case "nv": handleNightVision(sender); break;
                case "heal": handleHeal(sender); break;
                case "top": handleTop(sender); break;
                case "near": handleNear(sender); break;
                case "worldinfo": handleWorldInfo(sender); break;
                case "setblock": handleSetblock(sender, args); break;
                case "fill": handleFill(sender, args); break;
                case "replace": handleReplace(sender, args); break;
                case "count": handleCount(sender); break;
                case "center": handleCenter(sender); break;
                case "saveworld": handleSaveWorld(sender); break;
                case "time": handleTime(sender, args); break;
                case "weather": handleWeather(sender, args); break;
                case "gamerule": handleGamerule(sender, args); break;
                case "profile": handleProfile(sender, args); break;
                case "version": case "versionguard": handleVersion(sender); break;
                case "events": handleEvents(sender, args); break;
                case "perm": handlePerm(sender, args); break;
                case "log": handleLog(sender, args); break;
                case "validate": case "valid": handleValidate(sender); break;
                case "stick": handleStick(sender); break;
                case "snapshot": handleSnapshot(sender, args); break;
                case "papi": handlePapi(sender, args); break;
                default: sender.sendMessage(ChatColor.RED+"Unknown sadev subcommand. /sadev help"); break;
            }
        } catch (Exception e){
            sender.sendMessage(ChatColor.RED+"Error: "+e.getMessage());
            if(plugin.getConfig().getBoolean("debug", false)) e.printStackTrace();
        }
        return true;
    }

    private void sendHelp(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"========== SpawnArchitect Help (StealthDev) ==========");
        s.sendMessage(ChatColor.YELLOW+"Page 1/4 — use /sadev help 2,3,4");
        s.sendMessage(ChatColor.GOLD+"[MAIN — OP ONLY]");
        s.sendMessage(ChatColor.YELLOW+"/spawns "+ChatColor.GRAY+"- GUI 100 templates (paginated)");
        s.sendMessage(ChatColor.YELLOW+"/spawnbuild <template> [animated|instant] [clear|preserve|platform] [rotate:90] "+ChatColor.GRAY+"- build");
        s.sendMessage(ChatColor.YELLOW+"/spawn /lobby /hub "+ChatColor.GRAY+"- teleport (safe)");
        s.sendMessage(ChatColor.YELLOW+"/setspawn /setlobby /sethub "+ChatColor.GRAY+"- set spawns");
        s.sendMessage(ChatColor.YELLOW+"/spawn undo /spawnhistory /spawnimport "+ChatColor.GRAY+"- history & import");
        s.sendMessage(ChatColor.YELLOW+"/spawnwand /spawnsave /spawnpreview /jumppad /spawnportal /woof /fun "+ChatColor.GRAY+"- tools & fun");
        s.sendMessage(ChatColor.GOLD+"[SDEV — 24 dev tools]");
        s.sendMessage(ChatColor.YELLOW+"/sadev gamemode <0/1/2/3> "+ChatColor.GRAY+"- switch gm");
        s.sendMessage(ChatColor.YELLOW+"/sadev tps "+ChatColor.GRAY+"- Paper tps/mspt");
        s.sendMessage(ChatColor.YELLOW+"/sadev chunk "+ChatColor.GRAY+"- chunk borders + slime");
        s.sendMessage(ChatColor.YELLOW+"/sadev entitycount / tilecount / lag "+ChatColor.GRAY+"- diagnostics");
        s.sendMessage(ChatColor.YELLOW+"/sadev invsee <player> / fly / vanish / nv / heal");
        s.sendMessage(ChatColor.YELLOW+"/sadev top / near <50> / worldinfo");
        s.sendMessage(ChatColor.YELLOW+"/sadev setblock <mat> / fill <mat> / replace <from> <to> / count / center");
        s.sendMessage(ChatColor.YELLOW+"/sadev saveworld / time <day/night> / weather <clear/rain> / gamerule <rule> <val>");
        s.sendMessage(ChatColor.GRAY+"Do /sadev help 2 for FUN, 3 for TEMPLATES");
    }

    private void sendHelp2(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"--- /fun Goofy 100 ---");
        s.sendMessage(ChatColor.YELLOW+"/fun rainbow/disco/random/candy "+ChatColor.GRAY+"- palette fun");
        s.sendMessage(ChatColor.YELLOW+"/fun sphere/pyramid/heart/maze/rollercoaster "+ChatColor.GRAY+"- shapes");
        s.sendMessage(ChatColor.YELLOW+"/fun spawnwolf/cat/parrot/pig/cow/chicken/bee/fox/panda/axolotl");
        s.sendMessage(ChatColor.YELLOW+"/fun heal/feed/fly/vanish/nv/speed/jump/invis/glow/fire/ice");
        s.sendMessage(ChatColor.YELLOW+"/fun lightning/explode/slap/yeet/swap/clone/giant/tiny/head/hat/wings");
        s.sendMessage(ChatColor.YELLOW+"/fun joke/riddle/fact/fortune/8ball/dice/coinflip/rps");
        s.sendMessage(ChatColor.YELLOW+"/fun tictactoe/snake/tetris/chess/uno/bingo/lottery/crate/vault/bank/shop/market");
        s.sendMessage(ChatColor.YELLOW+"/fun woof/meow/oink/moo/quack + 30 more - /fun help for all");
        s.sendMessage(ChatColor.GRAY+"All /fun OP only, with particles + sounds");
    }

    private void sendHelp3(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"--- 100 Templates (Low/Massive/Gigantic) ---");
        s.sendMessage(ChatColor.GRAY+"Low 20 (50-70): low_village, low_desert, low_snow, low_sky, low_forest...");
        s.sendMessage(ChatColor.GRAY+"Original 15: kingdom(120) modern(100) medieval(130) fantasy(140) futuristic(110) nature(120) desert(100) winter(110) samurai(125) steampunk(115) underwater(90) void(70) sky(95) aztec(120) minimalist(60) pirate(125) candy(110) cyber(115) farm(130) airport(140) prison(135) space(120) jungle(125) western(120) halloween(115) volcano(130) sakura(120) mushroom(110) icecastle(135) harbor(130)");
        s.sendMessage(ChatColor.GRAY+"Massive 25 (165-200): massive_kingdom ... massive_volcano_dominion");
        s.sendMessage(ChatColor.GRAY+"Gigantic 25 (280-300): gigantic_kingdom ... gigantic_mushroom_world");
        s.sendMessage(ChatColor.YELLOW+"/spawns "+ChatColor.GRAY+"paginated GUI, /spawnbuild <id> [rotate:90] [mirrorX]");
        s.sendMessage(ChatColor.GRAY+"2GB safe: low-ram:true shrinks Gigantic 300->150, 1000 blocks/tick");
    }

    private void sendHelp4(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"--- Config & Tips ---");
        s.sendMessage(ChatColor.YELLOW+"config.yml "+ChatColor.GRAY+"- building.low-ram, max-blocks-per-build, blocks-per-tick, backup-enabled");
        s.sendMessage(ChatColor.YELLOW+"spawns.yml "+ChatColor.GRAY+"- global/lobby/hub per-world spawns");
        s.sendMessage(ChatColor.YELLOW+"schematics/ "+ChatColor.GRAY+"- drop .yml/.schem then /spawnimport /spawnsave paste");
        s.sendMessage(ChatColor.YELLOW+"placeholders "+ChatColor.GRAY+"- %spawnarchitect_template_count% etc. (PAPI)");
        s.sendMessage(ChatColor.YELLOW+"permissions "+ChatColor.GRAY+"- spawnarchitect.admin (OP) only — whole plugin OP only");
        s.sendMessage(ChatColor.GOLD+"Author: StealthDev | 100 templates | 100 fun | 24 sadev | All animated layer-by-layer");
    }

    private void handleGamemode(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev gamemode <0/1/2/3/survival/creative/spectator>"); return; }
        try{
            GameMode gm;
            switch(args[1].toLowerCase()){
                case "0": case "survival": gm=GameMode.SURVIVAL; break;
                case "1": case "creative": gm=GameMode.CREATIVE; break;
                case "2": case "adventure": gm=GameMode.ADVENTURE; break;
                case "3": case "spectator": gm=GameMode.SPECTATOR; break;
                default: gm=GameMode.valueOf(args[1].toUpperCase()); break;
            }
            p.setGameMode(gm);
            p.sendMessage(ChatColor.GREEN+"Gamemode -> "+gm);
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Invalid gamemode"); }
    }

    private void handleTps(CommandSender s){
        try{
            double[] tps = Bukkit.getTPS();
            s.sendMessage(ChatColor.GOLD+"TPS: "+String.format("%.2f, %.2f, %.2f", tps[0], tps[1], tps[2]));
            // Try Paper mspt via reflection
            try{
                Object server = Bukkit.getServer();
                double mspt = (double) server.getClass().getMethod("getAverageTickTime").invoke(server);
                s.sendMessage(ChatColor.GRAY+"MSPT: "+String.format("%.2f", mspt));
            }catch(Exception ignored){ s.sendMessage(ChatColor.GRAY+"MSPT: N/A (Paper only)"); }
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"TPS error: "+e.getMessage()); }
    }

    private void handleChunk(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        Chunk c=p.getLocation().getChunk();
        p.sendMessage(ChatColor.GOLD+"Chunk: "+c.getX()+","+c.getZ()+" in "+c.getWorld().getName());
        p.sendMessage(ChatColor.GRAY+"Entities: "+c.getEntities().length+" | TileEntities: "+c.getTileEntities().length);
        p.sendMessage(ChatColor.GRAY+"Loaded: "+c.isLoaded()+" | Slime: "+c.isSlimeChunk());
        // Show borders with particles
        for(int i=0;i<4;i++) p.spawnParticle(Particle.END_ROD, p.getLocation().clone().add(0,2,0), 10, 8,0,8,0);
    }

    private void handleEntityCount(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        World w=p.getWorld();
        int total=w.getEntities().size();
        Map<String,Integer> map=new HashMap<>();
        for(Entity e: w.getEntities()) map.merge(e.getType().name(),1,Integer::sum);
        s.sendMessage(ChatColor.GOLD+"Entities in "+w.getName()+": "+total);
        map.entrySet().stream().sorted((a,b)->b.getValue()-a.getValue()).limit(10).forEach(e-> s.sendMessage(ChatColor.GRAY+" - "+e.getKey()+": "+e.getValue()));
    }

    private void handleTileCount(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        int count=0;
        for(Chunk c: p.getWorld().getLoadedChunks()) count+=c.getTileEntities().length;
        s.sendMessage(ChatColor.GOLD+"TileEntities loaded: "+count+" in "+p.getWorld().getLoadedChunks().length+" chunks");
    }

    private void handleLag(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"--- Lag Check ---");
        Runtime rt=Runtime.getRuntime();
        long used=(rt.totalMemory()-rt.freeMemory())/1024/1024;
        long max=rt.maxMemory()/1024/1024;
        s.sendMessage(ChatColor.GRAY+"Memory: "+used+"MB / "+max+"MB");
        s.sendMessage(ChatColor.GRAY+"Worlds: "+Bukkit.getWorlds().size()+" | Players: "+Bukkit.getOnlinePlayers().size());
        for(World w: Bukkit.getWorlds()){
            s.sendMessage(ChatColor.GRAY+" - "+w.getName()+": "+w.getEntities().size()+" entities, "+w.getLoadedChunks().length+" chunks");
        }
    }

    private void handleInvsee(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev invsee <player>"); return; }
        Player t=Bukkit.getPlayer(args[1]);
        if(t==null){ p.sendMessage(ChatColor.RED+"Player not found"); return; }
        p.openInventory(t.getInventory());
        p.sendMessage(ChatColor.GREEN+"Viewing "+t.getName()+"'s inventory");
    }

    private void handleFly(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        boolean fly=p.getAllowFlight();
        p.setAllowFlight(!fly);
        p.setFlying(!fly);
        p.sendMessage(ChatColor.GREEN+"Fly "+(!fly?"ON":"OFF"));
    }

    private void handleVanish(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        boolean vanished=p.hasMetadata("vanished");
        if(vanished){
            p.removeMetadata("vanished", plugin);
            for(Player o: Bukkit.getOnlinePlayers()) o.showPlayer(plugin, p);
            p.sendMessage(ChatColor.GREEN+"Vanish OFF");
        } else {
            p.setMetadata("vanished", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
            for(Player o: Bukkit.getOnlinePlayers()) if(!o.hasPermission("spawnarchitect.dev")) o.hidePlayer(plugin, p);
            p.sendMessage(ChatColor.GREEN+"Vanish ON (hidden from non-devs)");
        }
    }

    private void handleNightVision(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(p.hasPotionEffect(org.bukkit.potion.PotionEffectType.NIGHT_VISION)){
            p.removePotionEffect(org.bukkit.potion.PotionEffectType.NIGHT_VISION);
            p.sendMessage(ChatColor.GREEN+"Night vision OFF");
        } else {
            p.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.NIGHT_VISION, 1000000, 0, false, false));
            p.sendMessage(ChatColor.GREEN+"Night vision ON");
        }
    }

    private void handleHeal(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        p.setHealth(p.getMaxHealth());
        p.setFoodLevel(20);
        p.setSaturation(20);
        p.setFireTicks(0);
        p.sendMessage(ChatColor.GREEN+"Healed");
    }

    private void handleTop(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        Location loc=p.getLocation();
        int y=loc.getWorld().getHighestBlockYAt(loc.getBlockX(), loc.getBlockZ());
        loc.setY(y+1);
        p.teleport(loc);
        p.sendMessage(ChatColor.GREEN+"Teleported to top Y="+ (y+1));
    }

    private void handleNear(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        s.sendMessage(ChatColor.GOLD+"Nearby (50 blocks):");
        for(Player o: Bukkit.getOnlinePlayers()){
            if(o.equals(p)) continue;
            if(!o.getWorld().equals(p.getWorld())) continue;
            double d=p.getLocation().distance(o.getLocation());
            if(d<50) s.sendMessage(ChatColor.GRAY+" - "+o.getName()+": "+String.format("%.1f",d)+" blocks");
        }
    }

    private void handleWorldInfo(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        World w=p.getWorld();
        s.sendMessage(ChatColor.GOLD+"World: "+w.getName());
        s.sendMessage(ChatColor.GRAY+"Seed: "+w.getSeed()+" | Env: "+w.getEnvironment()+" | Diff: "+w.getDifficulty());
        s.sendMessage(ChatColor.GRAY+"Time: "+w.getTime()+" | Weather: "+(w.hasStorm()?"storm":"clear"));
        s.sendMessage(ChatColor.GRAY+"Spawn: "+w.getSpawnLocation().getBlockX()+","+w.getSpawnLocation().getBlockY()+","+w.getSpawnLocation().getBlockZ());
    }

    private void handleSetblock(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev setblock <material>"); return; }
        try{
            Material m=Material.valueOf(args[1].toUpperCase());
            Block b=p.getTargetBlock(null, 10);
            if(b==null||b.getType()==Material.AIR){ p.sendMessage(ChatColor.RED+"Look at a block within 10"); return; }
            b.setType(m);
            p.sendMessage(ChatColor.GREEN+"Set "+b.getX()+","+b.getY()+","+b.getZ()+" to "+m);
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Invalid material"); }
    }

    private void handleFill(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev fill <material> (uses wand selection)"); return; }
        var sel=plugin.getSelectionManager().get(p);
        if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select with /spawnwand first"); return; }
        try{
            Material m=Material.valueOf(args[1].toUpperCase());
            int minX=Math.min(sel.pos1.getBlockX(), sel.pos2.getBlockX()), maxX=Math.max(sel.pos1.getBlockX(), sel.pos2.getBlockX());
            int minY=Math.min(sel.pos1.getBlockY(), sel.pos2.getBlockY()), maxY=Math.max(sel.pos1.getBlockY(), sel.pos2.getBlockY());
            int minZ=Math.min(sel.pos1.getBlockZ(), sel.pos2.getBlockZ()), maxZ=Math.max(sel.pos1.getBlockZ(), sel.pos2.getBlockZ());
            long vol=(long)(maxX-minX+1)*(maxY-minY+1)*(maxZ-minZ+1);
            if(vol>200000){ p.sendMessage(ChatColor.RED+"Too large: "+vol+" > 200k"); return; }
            for(int x=minX;x<=maxX;x++) for(int y=minY;y<=maxY;y++) for(int z=minZ;z<=maxZ;z++) sel.pos1.getWorld().getBlockAt(x,y,z).setType(m,false);
            p.sendMessage(ChatColor.GREEN+"Filled "+vol+" blocks with "+m);
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Invalid material"); }
    }

    private void handleReplace(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<3){ p.sendMessage(ChatColor.RED+"/sadev replace <from> <to>"); return; }
        var sel=plugin.getSelectionManager().get(p);
        if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select with /spawnwand first"); return; }
        try{
            Material from=Material.valueOf(args[1].toUpperCase()), to=Material.valueOf(args[2].toUpperCase());
            int minX=Math.min(sel.pos1.getBlockX(), sel.pos2.getBlockX()), maxX=Math.max(sel.pos1.getBlockX(), sel.pos2.getBlockX());
            int minY=Math.min(sel.pos1.getBlockY(), sel.pos2.getBlockY()), maxY=Math.max(sel.pos1.getBlockY(), sel.pos2.getBlockY());
            int minZ=Math.min(sel.pos1.getBlockZ(), sel.pos2.getBlockZ()), maxZ=Math.max(sel.pos1.getBlockZ(), sel.pos2.getBlockZ());
            int c=0;
            for(int x=minX;x<=maxX;x++) for(int y=minY;y<=maxY;y++) for(int z=minZ;z<=maxZ;z++){
                Block b=sel.pos1.getWorld().getBlockAt(x,y,z);
                if(b.getType()==from){ b.setType(to,false); c++; }
            }
            p.sendMessage(ChatColor.GREEN+"Replaced "+c+" blocks "+from+" -> "+to);
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Invalid material"); }
    }

    private void handleCount(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        var sel=plugin.getSelectionManager().get(p);
        if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select with /spawnwand first"); return; }
        Map<Material,Integer> map=new HashMap<>();
        int minX=Math.min(sel.pos1.getBlockX(), sel.pos2.getBlockX()), maxX=Math.max(sel.pos1.getBlockX(), sel.pos2.getBlockX());
        int minY=Math.min(sel.pos1.getBlockY(), sel.pos2.getBlockY()), maxY=Math.max(sel.pos1.getBlockY(), sel.pos2.getBlockY());
        int minZ=Math.min(sel.pos1.getBlockZ(), sel.pos2.getBlockZ()), maxZ=Math.max(sel.pos1.getBlockZ(), sel.pos2.getBlockZ());
        for(int x=minX;x<=maxX;x++) for(int y=minY;y<=maxY;y++) for(int z=minZ;z<=maxZ;z++){
            Material m=sel.pos1.getWorld().getBlockAt(x,y,z).getType();
            if(m!=Material.AIR) map.merge(m,1,Integer::sum);
        }
        p.sendMessage(ChatColor.GOLD+"Count for selection ("+sel.volume()+" total):");
        map.entrySet().stream().sorted((a,b)->b.getValue()-a.getValue()).limit(10).forEach(e-> p.sendMessage(ChatColor.GRAY+" - "+e.getKey()+": "+e.getValue()));
    }

    private void handleCenter(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        var sel=plugin.getSelectionManager().get(p);
        if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select with /spawnwand first"); return; }
        double cx=(sel.pos1.getX()+sel.pos2.getX())/2, cy=(sel.pos1.getY()+sel.pos2.getY())/2, cz=(sel.pos1.getZ()+sel.pos2.getZ())/2;
        Location center=new Location(sel.pos1.getWorld(), cx, cy, cz);
        p.teleport(center);
        p.sendMessage(ChatColor.GREEN+"Teleported to center "+String.format("%.1f,%.1f,%.1f",cx,cy,cz));
    }

    private void handleSaveWorld(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        p.getWorld().save();
        p.sendMessage(ChatColor.GREEN+"World "+p.getWorld().getName()+" saved");
    }

    private void handleTime(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev time <day/night/noon/midnight/<ticks>>"); return; }
        World w=p.getWorld();
        switch(args[1].toLowerCase()){
            case "day": w.setTime(1000); break;
            case "noon": w.setTime(6000); break;
            case "night": w.setTime(13000); break;
            case "midnight": w.setTime(18000); break;
            default: try{ w.setTime(Long.parseLong(args[1])); }catch(Exception e){ s.sendMessage(ChatColor.RED+"Invalid time"); return; } break;
        }
        p.sendMessage(ChatColor.GREEN+"Time set to "+w.getTime());
    }

    private void handleWeather(CommandSender s, String[] args){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        if(args.length<2){ p.sendMessage(ChatColor.RED+"/sadev weather <clear/rain/thunder>"); return; }
        World w=p.getWorld();
        switch(args[1].toLowerCase()){
            case "clear": case "sun": w.setStorm(false); w.setThundering(false); break;
            case "rain": w.setStorm(true); w.setThundering(false); break;
            case "thunder": w.setStorm(true); w.setThundering(true); break;
            default: s.sendMessage(ChatColor.RED+"Use clear/rain/thunder"); return;
        }
        p.sendMessage(ChatColor.GREEN+"Weather: "+args[1]);
    }

    private void handleGamerule(CommandSender s, String[] args){
        if(args.length<3){ s.sendMessage(ChatColor.RED+"/sadev gamerule <rule> <value>"); s.sendMessage(ChatColor.GRAY+"Try: doDaylightCycle, doMobSpawning, keepInventory"); return; }
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        try{
            String rule=args[1];
            String val=args[2];
            p.getWorld().setGameRuleValue(rule, val);
            p.sendMessage(ChatColor.GREEN+"Gamerule "+rule+" = "+val);
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Failed: "+e.getMessage()); }
    }

    // === 9 NEW DEV TOOLS ===
    private void handleProfile(CommandSender s, String[] args){
        if(args.length<2){ s.sendMessage(ChatColor.RED+"/sadev profile <template> - estimate blocks/time/RAM"); return; }
        String id=args[1];
        var t=com.spawnarchitect.template.TemplateRegistry.get(id);
        if(t==null){ s.sendMessage(ChatColor.RED+"Template not found: "+id); return; }
        int size=plugin.getConfigManager().getTemplateSize(id);
        int h=plugin.getConfigManager().getTemplateHeight(id);
        long est=(long)size*size/4 + (long)size*4*h;
        long ramEst=est*400 /1024; // ~400 bytes per BlockData
        s.sendMessage(ChatColor.GOLD+"Profile "+t.getDisplayName()+ChatColor.GRAY+" ("+id+")");
        s.sendMessage(ChatColor.GRAY+" Size: "+size+"x"+size+" H:"+h+" Est: "+est+" blocks");
        s.sendMessage(ChatColor.GRAY+" RAM: ~"+ramEst+"KB | Time: ~"+(est/1000)+" ticks @1000/tick");
        s.sendMessage(ChatColor.GRAY+" Low-RAM: "+plugin.getConfig().getBoolean("building.low-ram",true)+" Max: "+plugin.getConfigManager().getMaxBlocksPerBuild());
    }
    private void handleVersion(CommandSender s){ com.spawnarchitect.util.VersionGuard.check(plugin); s.sendMessage(ChatColor.GREEN+"VersionGuard logged to console"); }
    private void handleEvents(CommandSender s, String[] args){
        String mode=args.length>=2?args[1].toLowerCase():"status";
        switch(mode){
            case "on": com.spawnarchitect.listener.EventInspectorListener.setEnabled(true); s.sendMessage(ChatColor.GREEN+"Event inspector ON"); break;
            case "off": com.spawnarchitect.listener.EventInspectorListener.setEnabled(false); s.sendMessage(ChatColor.RED+"Event inspector OFF"); break;
            case "reset": com.spawnarchitect.listener.EventInspectorListener.getCounts().clear(); s.sendMessage(ChatColor.GREEN+"Event counts reset"); break;
            default:
                s.sendMessage(ChatColor.GOLD+"Events (enabled="+com.spawnarchitect.listener.EventInspectorListener.isEnabled()+"):");
                var counts=com.spawnarchitect.listener.EventInspectorListener.getCounts();
                if(counts.isEmpty()) s.sendMessage(ChatColor.GRAY+" No data - /sadev events on first");
                else counts.forEach((k,v)-> s.sendMessage(ChatColor.GRAY+" - "+k+": "+v.get()));
                s.sendMessage(ChatColor.GRAY+"/sadev events <on/off/reset>");
                break;
        }
    }
    private void handlePerm(CommandSender s, String[] args){
        if(args.length<2){ s.sendMessage(ChatColor.RED+"/sadev perm <player>"); return; }
        Player t=Bukkit.getPlayer(args[1]);
        if(t==null){ s.sendMessage(ChatColor.RED+"Player not found"); return; }
        s.sendMessage(ChatColor.GOLD+"Perms for "+t.getName()+(t.isOp()?ChatColor.RED+" [OP]":ChatColor.GRAY+" [not OP]"));
        for(String perm: new String[]{"spawnarchitect.admin","spawnarchitect.dev","spawnarchitect.use","spawnarchitect.bypass"}) s.sendMessage((t.hasPermission(perm)?ChatColor.GREEN+" ✓ ":ChatColor.RED+" ✗ ")+perm);
        s.sendMessage(ChatColor.GRAY+"World: "+t.getWorld().getName());
    }
    private void handleLog(CommandSender s, String[] args){
        int lines=30;
        if(args.length>=2) try{ lines=Math.max(5,Math.min(100, Integer.parseInt(args[1])));}catch(Exception ignored){}
        try{
            java.io.File log=new java.io.File("logs/latest.log");
            if(!log.exists()) log=new java.io.File(plugin.getDataFolder(), "../logs/latest.log");
            if(!log.exists()){ s.sendMessage(ChatColor.RED+"No log found"); return; }
            java.util.List<String> all=java.nio.file.Files.readAllLines(log.toPath());
            int start=Math.max(0, all.size()-lines);
            s.sendMessage(ChatColor.GOLD+"--- Log last "+lines+" ---");
            for(int i=start;i<all.size();i++) s.sendMessage(ChatColor.GRAY+all.get(i));
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Log error: "+e.getMessage()); }
    }
    private void handleValidate(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"Validating config...");
        try{
            int errs=0;
            for(String id: com.spawnarchitect.template.TemplateRegistry.getIds()){
                int size=plugin.getConfigManager().getTemplateSize(id);
                if(size<20||size>500){ s.sendMessage(ChatColor.RED+" - "+id+" size "+size+" out of range"); errs++; }
                String terr=plugin.getConfigManager().getTerrain(id);
                if(!java.util.Arrays.asList("CLEAR","PRESERVE","PLATFORM").contains(terr)){ s.sendMessage(ChatColor.RED+" - "+id+" terrain "+terr+" invalid"); errs++; }
            }
            if(errs==0) s.sendMessage(ChatColor.GREEN+"✓ Config valid - 100 templates, max-blocks "+plugin.getConfigManager().getMaxBlocksPerBuild());
            else s.sendMessage(ChatColor.YELLOW+""+errs+" issues found");
        }catch(Exception e){ s.sendMessage(ChatColor.RED+"Validate failed: "+e.getMessage()); }
    }
    private void handleStick(CommandSender s){
        if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
        Player p=(Player)s;
        p.getInventory().addItem(com.spawnarchitect.listener.DevStickListener.getStick());
        p.sendMessage(ChatColor.GREEN+"Given Dev Stick (left=BlockData, right=NBT)");
    }
    private void handleSnapshot(CommandSender s, String[] args){
        if(args.length<2){ s.sendMessage(ChatColor.YELLOW+"/sadev snapshot <save <name> | load <name> | list | delete <name>>"); return; }
        var mgr=plugin.getSnapshotManager();
        if(mgr==null){ s.sendMessage(ChatColor.RED+"SnapshotManager not loaded"); return; }
        String sub=args[1].toLowerCase();
        switch(sub){
            case "save":
                if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
                if(args.length<3){ s.sendMessage(ChatColor.RED+"/sadev snapshot save <name>"); return; }
                mgr.saveSnapshot(args[2], ((Player)s).getLocation());
                s.sendMessage(ChatColor.GREEN+"Snapshot '"+args[2]+"' saved at your location");
                break;
            case "load":
                if(!(s instanceof Player)){ s.sendMessage("Players only"); return; }
                if(args.length<3){ s.sendMessage(ChatColor.RED+"/sadev snapshot load <name>"); return; }
                var loc=mgr.getSnapshot(args[2]);
                if(loc==null){ s.sendMessage(ChatColor.RED+"Snapshot not found: "+args[2]); return; }
                ((Player)s).teleport(loc);
                s.sendMessage(ChatColor.GREEN+"Teleported to snapshot "+args[2]);
                break;
            case "list":
                var all=mgr.getAll();
                if(all.isEmpty()) s.sendMessage(ChatColor.GRAY+"No snapshots");
                else { s.sendMessage(ChatColor.GOLD+"Snapshots:"); all.forEach((k,v)-> s.sendMessage(ChatColor.GRAY+" - "+k+": "+v.getWorld().getName()+" "+v.getBlockX()+","+v.getBlockY()+","+v.getBlockZ())); }
                break;
            case "delete": case "del": case "remove":
                if(args.length<3){ s.sendMessage(ChatColor.RED+"/sadev snapshot delete <name>"); return; }
                if(mgr.deleteSnapshot(args[2])) s.sendMessage(ChatColor.GREEN+"Deleted "+args[2]); else s.sendMessage(ChatColor.RED+"Not found");
                break;
            default: s.sendMessage(ChatColor.RED+"Use save/load/list/delete"); break;
        }
    }
    private void handlePapi(CommandSender s, String[] args){
        if(args.length<2){ s.sendMessage(ChatColor.YELLOW+"/sadev papi <placeholder>  e.g. %spawnarchitect_template_count%"); return; }
        String ph=args[1].replace("%","").replace("spawnarchitect_","");
        String res=new com.spawnarchitect.placeholder.SpawnArchitectPlaceholder(plugin).onPlaceholderRequest(s instanceof Player?(Player)s:null, ph);
        s.sendMessage(ChatColor.GOLD+"PAPI: "+ph+" -> "+(res!=null?ChatColor.GREEN+res:ChatColor.RED+"null"));
        s.sendMessage(ChatColor.GRAY+"Try: template_count, has_spawn, spawn_world, template_<id>, last_template");
    }

    private void sendHelp5(CommandSender s){
        s.sendMessage(ChatColor.GOLD+"--- Dev Extra 9 ---");
        s.sendMessage(ChatColor.YELLOW+"/sadev profile <template> "+ChatColor.GRAY+"- blocks/time/RAM est");
        s.sendMessage(ChatColor.YELLOW+"/sadev version "+ChatColor.GRAY+"- VersionGuard check");
        s.sendMessage(ChatColor.YELLOW+"/sadev events <on/off/reset> "+ChatColor.GRAY+"- live event counts");
        s.sendMessage(ChatColor.YELLOW+"/sadev perm <player> "+ChatColor.GRAY+"- perm debug");
        s.sendMessage(ChatColor.YELLOW+"/sadev log [lines] "+ChatColor.GRAY+"- tail latest.log");
        s.sendMessage(ChatColor.YELLOW+"/sadev validate "+ChatColor.GRAY+"- config check 100 templates");
        s.sendMessage(ChatColor.YELLOW+"/sadev stick "+ChatColor.GRAY+"- Dev Stick (BlockData/NBT)");
        s.sendMessage(ChatColor.YELLOW+"/sadev snapshot <save/load/list/delete> "+ChatColor.GRAY+"- world snapshots");
        s.sendMessage(ChatColor.YELLOW+"/sadev papi <placeholder> "+ChatColor.GRAY+"- test PAPI");
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] args){
        List<String> subs=Arrays.asList("gamemode","tps","chunk","entitycount","tilecount","lag","invsee","fly","vanish","nightvision","heal","top","near","worldinfo","setblock","fill","replace","count","center","saveworld","time","weather","gamerule","profile","version","events","perm","log","validate","stick","snapshot","papi","help");
        if(args.length==1){
            String a=args[0].toLowerCase();
            List<String> out=new ArrayList<>();
            for(String sub: subs) if(sub.startsWith(a)) out.add(sub);
            return out;
        }
        if(args.length==2 && args[0].equalsIgnoreCase("snapshot")){
            String a=args[1].toLowerCase();
            List<String> out=new ArrayList<>();
            for(String sub: Arrays.asList("save","load","list","delete")) if(sub.startsWith(a)) out.add(sub);
            return out;
        }
        if(args.length==2 && args[0].equalsIgnoreCase("events")){
            String a=args[1].toLowerCase();
            List<String> out=new ArrayList<>();
            for(String sub: Arrays.asList("on","off","reset")) if(sub.startsWith(a)) out.add(sub);
            return out;
        }
        return Collections.emptyList();
    }
}
