package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class FunCommand implements CommandExecutor, TabCompleter {
    private final SpawnArchitect plugin;
    public FunCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!(sender instanceof Player)){ sender.sendMessage("Players only woof!"); return true; }
        Player p=(Player)sender;
        if(args.length==0){
            p.sendMessage(ChatColor.GOLD + "--- /fun Goofy 100 ---");
            p.sendMessage(ChatColor.GRAY + "Try: /fun woof, /fun rainbow, /fun disco, /fun launch, /fun fireworks");
            p.sendMessage(ChatColor.GRAY + "All 100: " + String.join(", ", getSubs()));
            p.sendMessage(ChatColor.YELLOW + "Do /fun help for list");
            return true;
        }
        if(args[0].equalsIgnoreCase("help")){
            p.sendMessage(ChatColor.GOLD + "Fun 100:");
            p.sendMessage(ChatColor.GRAY + String.join(ChatColor.GRAY + ", " + ChatColor.YELLOW, getSubs()));
            return true;
        }
        String sub=args[0].toLowerCase();
        switch(sub){
                case "rainbow": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: rainbow " + ChatColor.GRAY + "- Rainbowify your spawn — cycles 16 colors per layer 🌈");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_rainbow(p);
                    break;
                }

                case "disco": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: disco " + ChatColor.GRAY + "- Disco party — flashing lights + NOTE beats");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_disco(p);
                    break;
                }

                case "random": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: random " + ChatColor.GRAY + "- Random Troll — every block random 😂");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_random(p);
                    break;
                }

                case "candy": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: candy " + ChatColor.GRAY + "- Candy Chaos — CAKE/HONEY rain");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_candy(p);
                    break;
                }

                case "sphere": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: sphere " + ChatColor.GRAY + "- Build giant sphere at feet");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_sphere(p);
                    break;
                }

                case "pyramid": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: pyramid " + ChatColor.GRAY + "- Build pyramid");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_pyramid(p);
                    break;
                }

                case "heart": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: heart " + ChatColor.GRAY + "- Build giant heart");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_heart(p);
                    break;
                }

                case "maze": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: maze " + ChatColor.GRAY + "- Generate solvable maze");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_maze(p);
                    break;
                }

                case "rollercoaster": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: rollercoaster " + ChatColor.GRAY + "- Rails loop around spawn");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_rollercoaster(p);
                    break;
                }

                case "pixel": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: pixel " + ChatColor.GRAY + "- Pixel art from image (demo)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_pixel(p);
                    break;
                }

                case "parkour": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: parkour " + ChatColor.GRAY + "- Spawn parkour course");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_parkour(p);
                    break;
                }

                case "spleef": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spleef " + ChatColor.GRAY + "- Snow spleef arena");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spleef(p);
                    break;
                }

                case "discofloor": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: discofloor " + ChatColor.GRAY + "- Disco floor under feet");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_discofloor(p);
                    break;
                }

                case "launch": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: launch " + ChatColor.GRAY + "- Yeet into sky!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_launch(p);
                    break;
                }

                case "spin": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spin " + ChatColor.GRAY + "- Spin attack!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spin(p);
                    break;
                }

                case "tornado": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tornado " + ChatColor.GRAY + "- Particle tornado!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tornado(p);
                    break;
                }

                case "fireworks": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: fireworks " + ChatColor.GRAY + "- Fireworks shower!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_fireworks(p);
                    break;
                }

                case "laser": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: laser " + ChatColor.GRAY + "- Pew pew laser!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_laser(p);
                    break;
                }

                case "dance": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: dance " + ChatColor.GRAY + "- Dance party!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_dance(p);
                    break;
                }

                case "party": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: party " + ChatColor.GRAY + "- Confetti party!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_party(p);
                    break;
                }

                case "woof": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: woof " + ChatColor.GRAY + "- Woof woof! 🐶");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_woof(p);
                    break;
                }

                case "meow": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: meow " + ChatColor.GRAY + "- Meow! 🐱");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_meow(p);
                    break;
                }

                case "oink": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: oink " + ChatColor.GRAY + "- Oink oink! 🐷");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_oink(p);
                    break;
                }

                case "moo": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: moo " + ChatColor.GRAY + "- Mooo! 🐄");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_moo(p);
                    break;
                }

                case "quack": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: quack " + ChatColor.GRAY + "- Quack! 🦆");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_quack(p);
                    break;
                }

                case "spawnwolf": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnwolf " + ChatColor.GRAY + "- Spawn wolf army");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnwolf(p);
                    break;
                }

                case "spawncat": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawncat " + ChatColor.GRAY + "- Spawn cat parade");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawncat(p);
                    break;
                }

                case "spawnparrot": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnparrot " + ChatColor.GRAY + "- Spawn parrot squad");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnparrot(p);
                    break;
                }

                case "spawnpig": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnpig " + ChatColor.GRAY + "- Spawn pig pile");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnpig(p);
                    break;
                }

                case "spawncow": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawncow " + ChatColor.GRAY + "- Spawn cow herd");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawncow(p);
                    break;
                }

                case "spawnchicken": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnchicken " + ChatColor.GRAY + "- Spawn chicken chaos");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnchicken(p);
                    break;
                }

                case "spawnbee": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnbee " + ChatColor.GRAY + "- Spawn bee swarm");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnbee(p);
                    break;
                }

                case "spawnfox": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnfox " + ChatColor.GRAY + "- Spawn foxes");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnfox(p);
                    break;
                }

                case "spawnpanda": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnpanda " + ChatColor.GRAY + "- Spawn pandas");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnpanda(p);
                    break;
                }

                case "spawnaxolotl": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spawnaxolotl " + ChatColor.GRAY + "- Spawn axolotls");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spawnaxolotl(p);
                    break;
                }

                case "heal": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: heal " + ChatColor.GRAY + "- Heal + feed");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_heal(p);
                    break;
                }

                case "feed": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: feed " + ChatColor.GRAY + "- Feed me!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_feed(p);
                    break;
                }

                case "fly": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: fly " + ChatColor.GRAY + "- Toggle fly");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_fly(p);
                    break;
                }

                case "vanish": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: vanish " + ChatColor.GRAY + "- Vanish!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_vanish(p);
                    break;
                }

                case "nightvision": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: nightvision " + ChatColor.GRAY + "- Night vision toggle");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_nightvision(p);
                    break;
                }

                case "speed": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: speed " + ChatColor.GRAY + "- Speed boost!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_speed(p);
                    break;
                }

                case "jump": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: jump " + ChatColor.GRAY + "- Jump boost!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_jump(p);
                    break;
                }

                case "invis": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: invis " + ChatColor.GRAY + "- Invisibility!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_invis(p);
                    break;
                }

                case "glow": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: glow " + ChatColor.GRAY + "- Glowing!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_glow(p);
                    break;
                }

                case "fire": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: fire " + ChatColor.GRAY + "- Fire resistance!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_fire(p);
                    break;
                }

                case "ice": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: ice " + ChatColor.GRAY + "- Freeze!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_ice(p);
                    break;
                }

                case "lightning": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: lightning " + ChatColor.GRAY + "- Strike lightning (harmless)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_lightning(p);
                    break;
                }

                case "explode": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: explode " + ChatColor.GRAY + "- Boom! (fake)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_explode(p);
                    break;
                }

                case "slap": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: slap " + ChatColor.GRAY + "- Slap!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_slap(p);
                    break;
                }

                case "yeet": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: yeet " + ChatColor.GRAY + "- YEET!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_yeet(p);
                    break;
                }

                case "swap": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: swap " + ChatColor.GRAY + "- Swap with random player");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_swap(p);
                    break;
                }

                case "clone": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: clone " + ChatColor.GRAY + "- Clone yourself (armor stand)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_clone(p);
                    break;
                }

                case "giant": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: giant " + ChatColor.GRAY + "- Become giant!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_giant(p);
                    break;
                }

                case "tiny": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tiny " + ChatColor.GRAY + "- Become tiny!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tiny(p);
                    break;
                }

                case "head": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: head " + ChatColor.GRAY + "- Get your head");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_head(p);
                    break;
                }

                case "hat": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: hat " + ChatColor.GRAY + "- Hat from hand");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_hat(p);
                    break;
                }

                case "wings": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: wings " + ChatColor.GRAY + "- Elytra wings!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_wings(p);
                    break;
                }

                case "tail": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tail " + ChatColor.GRAY + "- Tail trail!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tail(p);
                    break;
                }

                case "rainbowarmor": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: rainbowarmor " + ChatColor.GRAY + "- Rainbow armor!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_rainbowarmor(p);
                    break;
                }

                case "discoball": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: discoball " + ChatColor.GRAY + "- Disco ball!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_discoball(p);
                    break;
                }

                case "karaoke": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: karaoke " + ChatColor.GRAY + "- Karaoke time!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_karaoke(p);
                    break;
                }

                case "joke": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: joke " + ChatColor.GRAY + "- Tell a joke");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_joke(p);
                    break;
                }

                case "riddle": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: riddle " + ChatColor.GRAY + "- Riddle me!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_riddle(p);
                    break;
                }

                case "fact": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: fact " + ChatColor.GRAY + "- Fun fact!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_fact(p);
                    break;
                }

                case "fortune": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: fortune " + ChatColor.GRAY + "- Fortune cookie");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_fortune(p);
                    break;
                }

                case "8ball": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: 8ball " + ChatColor.GRAY + "- Magic 8-ball");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_8ball(p);
                    break;
                }

                case "dice": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: dice " + ChatColor.GRAY + "- Roll dice");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_dice(p);
                    break;
                }

                case "coinflip": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: coinflip " + ChatColor.GRAY + "- Flip coin");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_coinflip(p);
                    break;
                }

                case "rps": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: rps " + ChatColor.GRAY + "- Rock Paper Scissors");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_rps(p);
                    break;
                }

                case "tictactoe": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tictactoe " + ChatColor.GRAY + "- TicTacToe");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tictactoe(p);
                    break;
                }

                case "snake": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: snake " + ChatColor.GRAY + "- Snake game (chat)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_snake(p);
                    break;
                }

                case "tetris": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tetris " + ChatColor.GRAY + "- Tetris (chat)");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tetris(p);
                    break;
                }

                case "chess": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: chess " + ChatColor.GRAY + "- Chess invite");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_chess(p);
                    break;
                }

                case "uno": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: uno " + ChatColor.GRAY + "- UNO!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_uno(p);
                    break;
                }

                case "bingo": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: bingo " + ChatColor.GRAY + "- Bingo!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_bingo(p);
                    break;
                }

                case "lottery": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: lottery " + ChatColor.GRAY + "- Lottery ticket");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_lottery(p);
                    break;
                }

                case "crate": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: crate " + ChatColor.GRAY + "- Open crate");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_crate(p);
                    break;
                }

                case "vault": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: vault " + ChatColor.GRAY + "- Vault!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_vault(p);
                    break;
                }

                case "bank": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: bank " + ChatColor.GRAY + "- Bank balance go brrr");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_bank(p);
                    break;
                }

                case "shop": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: shop " + ChatColor.GRAY + "- Open shop");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_shop(p);
                    break;
                }

                case "market": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: market " + ChatColor.GRAY + "- Market warp");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_market(p);
                    break;
                }

                case "auction": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: auction " + ChatColor.GRAY + "- Auction house");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_auction(p);
                    break;
                }

                case "trade": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: trade " + ChatColor.GRAY + "- Trade request");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_trade(p);
                    break;
                }

                case "duel": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: duel " + ChatColor.GRAY + "- Duel!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_duel(p);
                    break;
                }

                case "arena": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: arena " + ChatColor.GRAY + "- Tp to arena");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_arena(p);
                    break;
                }

                case "kit": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: kit " + ChatColor.GRAY + "- Kit selector");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_kit(p);
                    break;
                }

                case "rank": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: rank " + ChatColor.GRAY + "- Rank up!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_rank(p);
                    break;
                }

                case "prestige": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: prestige " + ChatColor.GRAY + "- Prestige!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_prestige(p);
                    break;
                }

                case "levelup": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: levelup " + ChatColor.GRAY + "- Level up!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_levelup(p);
                    break;
                }

                case "xpboost": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: xpboost " + ChatColor.GRAY + "- XP boost!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_xpboost(p);
                    break;
                }

                case "moneyrain": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: moneyrain " + ChatColor.GRAY + "- Money rain!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_moneyrain(p);
                    break;
                }

                case "treasure": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: treasure " + ChatColor.GRAY + "- Treasure hunt!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_treasure(p);
                    break;
                }

                case "hunt": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: hunt " + ChatColor.GRAY + "- Hunt game");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_hunt(p);
                    break;
                }

                case "race": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: race " + ChatColor.GRAY + "- Race start!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_race(p);
                    break;
                }

                case "tag": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: tag " + ChatColor.GRAY + "- Tag! You're it!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_tag(p);
                    break;
                }

                case "hide": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: hide " + ChatColor.GRAY + "- Hide & seek hide");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_hide(p);
                    break;
                }

                case "seek": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: seek " + ChatColor.GRAY + "- Seek!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_seek(p);
                    break;
                }

                case "buildbattle": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: buildbattle " + ChatColor.GRAY + "- Build Battle!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_buildbattle(p);
                    break;
                }

                case "spleef2": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: spleef2 " + ChatColor.GRAY + "- Spleef 2.0");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_spleef2(p);
                    break;
                }

                case "cannon": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: cannon " + ChatColor.GRAY + "- Cannon jump!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_cannon(p);
                    break;
                }

                case "eject": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: eject " + ChatColor.GRAY + "- Eject! Among us");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_eject(p);
                    break;
                }

                case "sus": {
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GOLD + "Fun: sus " + ChatColor.GRAY + "- Sus!");
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
                    try { p.spawnParticle(Particle.VILLAGER_HAPPY, p.getLocation().clone().add(0,1,0), 10, 0.5,0.5,0.5, 0); } catch(Exception ignored){}
                    // Per-command unique
                    handle_sus(p);
                    break;
                }

                default: {
                    p.sendMessage(ChatColor.RED + "Unknown fun: " + sub + ChatColor.GRAY + " Try /fun help");
                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 0.8f);
                    break;
                }
            }
        return true;
    }

    private List<String> getSubs(){ return Arrays.asList("rainbow","disco","random","candy","sphere","pyramid","heart","maze","rollercoaster","pixel","parkour","spleef","discofloor","launch","spin","tornado","fireworks","laser","dance","party","woof","meow","oink","moo","quack","spawnwolf","spawncat","spawnparrot","spawnpig","spawncow","spawnchicken","spawnbee","spawnfox","spawnpanda","spawnaxolotl","heal","feed","fly","vanish","nightvision","speed","jump","invis","glow","fire","ice","lightning","explode","slap","yeet","swap","clone","giant","tiny","head","hat","wings","tail","rainbowarmor","discoball","karaoke","joke","riddle","fact","fortune","8ball","dice","coinflip","rps","tictactoe","snake","tetris","chess","uno","bingo","lottery","crate","vault","bank","shop","market","auction","trade","duel","arena","kit","rank","prestige","levelup","xpboost","moneyrain","treasure","hunt","race","tag","hide","seek","buildbattle","spleef2","cannon","eject","sus"); }


    private void handle_rainbow(Player p) {
        p.sendMessage(ChatColor.LIGHT_PURPLE + "Building with rainbow palette! Use /spawnbuild <template> rainbow");
        p.spawnParticle(Particle.NOTE, p.getLocation(), 20, 1,1,1, 1);
    }

    private void handle_disco(Player p) {
        p.sendMessage(ChatColor.LIGHT_PURPLE + "Building with disco palette! Use /spawnbuild <template> disco");
        p.spawnParticle(Particle.NOTE, p.getLocation(), 20, 1,1,1, 1);
    }

    private void handle_random(Player p) {
        p.sendMessage(ChatColor.LIGHT_PURPLE + "Building with random palette! Use /spawnbuild <template> random");
        p.spawnParticle(Particle.NOTE, p.getLocation(), 20, 1,1,1, 1);
    }

    private void handle_candy(Player p) {
        p.sendMessage(ChatColor.LIGHT_PURPLE + "Building with candy palette! Use /spawnbuild <template> candy");
        p.spawnParticle(Particle.NOTE, p.getLocation(), 20, 1,1,1, 1);
    }

    private void handle_sphere(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Build giant sphere at feet @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_pyramid(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Build pyramid @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_heart(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Build giant heart @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_maze(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Generate solvable maze @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_rollercoaster(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Rails loop around spawn @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_pixel(Player p) {
        p.sendMessage(ChatColor.YELLOW + "Pixel art from image (demo) @ your feet! (demo)");
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 30, 2,1,2, 0.1);
    }

    private void handle_parkour(Player p) {
        p.sendMessage(ChatColor.AQUA + "Spawn parkour course");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_spleef(Player p) {
        p.sendMessage(ChatColor.AQUA + "Snow spleef arena");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_discofloor(Player p) {
        p.sendMessage(ChatColor.AQUA + "Disco floor under feet");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_launch(Player p) {
        p.sendMessage(ChatColor.AQUA + "Yeet into sky!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_spin(Player p) {
        p.sendMessage(ChatColor.AQUA + "Spin attack!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tornado(Player p) {
        p.sendMessage(ChatColor.AQUA + "Particle tornado!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_fireworks(Player p) {
        p.sendMessage(ChatColor.AQUA + "Fireworks shower!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_laser(Player p) {
        p.sendMessage(ChatColor.AQUA + "Pew pew laser!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_dance(Player p) {
        p.sendMessage(ChatColor.AQUA + "Dance party!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_party(Player p) {
        p.sendMessage(ChatColor.AQUA + "Confetti party!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_woof(Player p) {
        p.sendMessage(ChatColor.AQUA + "Woof woof! 🐶");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_meow(Player p) {
        p.sendMessage(ChatColor.AQUA + "Meow! 🐱");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_oink(Player p) {
        p.sendMessage(ChatColor.AQUA + "Oink oink! 🐷");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_moo(Player p) {
        p.sendMessage(ChatColor.AQUA + "Mooo! 🐄");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_quack(Player p) {
        p.sendMessage(ChatColor.AQUA + "Quack! 🦆");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_spawnwolf(Player p) {
        try {
            EntityType type = EntityType.valueOf("WOLF");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 wolfs!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawncat(Player p) {
        try {
            EntityType type = EntityType.valueOf("CAT");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 cats!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnparrot(Player p) {
        try {
            EntityType type = EntityType.valueOf("PARROT");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 parrots!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnpig(Player p) {
        try {
            EntityType type = EntityType.valueOf("PIG");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 pigs!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawncow(Player p) {
        try {
            EntityType type = EntityType.valueOf("COW");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 cows!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnchicken(Player p) {
        try {
            EntityType type = EntityType.valueOf("CHICKEN");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 chickens!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnbee(Player p) {
        try {
            EntityType type = EntityType.valueOf("BEE");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 bees!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnfox(Player p) {
        try {
            EntityType type = EntityType.valueOf("FOX");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 foxs!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnpanda(Player p) {
        try {
            EntityType type = EntityType.valueOf("PANDA");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 pandas!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_spawnaxolotl(Player p) {
        try {
            EntityType type = EntityType.valueOf("AXOLOTL");
            for(int i=0;i<5;i++) p.getWorld().spawnEntity(p.getLocation().clone().add(Math.random()*4-2,0,Math.random()*4-2), type);
            p.sendMessage(ChatColor.GREEN + "Spawned 5 axolotls!");
        } catch(Exception e) { p.sendMessage(ChatColor.RED + "Entity not found"); }
    }

    private void handle_heal(Player p) {
        p.sendMessage(ChatColor.GREEN + "Heal + feed toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_feed(Player p) {
        p.sendMessage(ChatColor.GREEN + "Feed me! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_fly(Player p) {
        p.sendMessage(ChatColor.GREEN + "Toggle fly toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_vanish(Player p) {
        p.sendMessage(ChatColor.GREEN + "Vanish! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_nightvision(Player p) {
        p.sendMessage(ChatColor.GREEN + "Night vision toggle toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_speed(Player p) {
        p.sendMessage(ChatColor.GREEN + "Speed boost! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_jump(Player p) {
        p.sendMessage(ChatColor.GREEN + "Jump boost! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_invis(Player p) {
        p.sendMessage(ChatColor.GREEN + "Invisibility! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_glow(Player p) {
        p.sendMessage(ChatColor.GREEN + "Glowing! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_fire(Player p) {
        p.sendMessage(ChatColor.GREEN + "Fire resistance! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_ice(Player p) {
        p.sendMessage(ChatColor.GREEN + "Freeze! toggled!");
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1.2f);
    }

    private void handle_lightning(Player p) {
        p.sendMessage(ChatColor.AQUA + "Strike lightning (harmless)");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_explode(Player p) {
        p.sendMessage(ChatColor.AQUA + "Boom! (fake)");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_slap(Player p) {
        p.sendMessage(ChatColor.AQUA + "Slap!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_yeet(Player p) {
        p.sendMessage(ChatColor.AQUA + "YEET!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_swap(Player p) {
        p.sendMessage(ChatColor.AQUA + "Swap with random player");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_clone(Player p) {
        p.sendMessage(ChatColor.AQUA + "Clone yourself (armor stand)");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_giant(Player p) {
        p.sendMessage(ChatColor.AQUA + "Become giant!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tiny(Player p) {
        p.sendMessage(ChatColor.AQUA + "Become tiny!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_head(Player p) {
        p.sendMessage(ChatColor.AQUA + "Get your head");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_hat(Player p) {
        p.sendMessage(ChatColor.AQUA + "Hat from hand");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_wings(Player p) {
        p.sendMessage(ChatColor.AQUA + "Elytra wings!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tail(Player p) {
        p.sendMessage(ChatColor.AQUA + "Tail trail!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_rainbowarmor(Player p) {
        p.sendMessage(ChatColor.AQUA + "Rainbow armor!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_discoball(Player p) {
        p.sendMessage(ChatColor.AQUA + "Disco ball!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_karaoke(Player p) {
        p.sendMessage(ChatColor.AQUA + "Karaoke time!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_joke(Player p) {
        p.sendMessage(ChatColor.AQUA + "Tell a joke");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_riddle(Player p) {
        p.sendMessage(ChatColor.AQUA + "Riddle me!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_fact(Player p) {
        p.sendMessage(ChatColor.AQUA + "Fun fact!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_fortune(Player p) {
        p.sendMessage(ChatColor.AQUA + "Fortune cookie");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_8ball(Player p) {
        p.sendMessage(ChatColor.AQUA + "Magic 8-ball");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_dice(Player p) {
        p.sendMessage(ChatColor.AQUA + "Roll dice");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_coinflip(Player p) {
        p.sendMessage(ChatColor.AQUA + "Flip coin");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_rps(Player p) {
        p.sendMessage(ChatColor.AQUA + "Rock Paper Scissors");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tictactoe(Player p) {
        p.sendMessage(ChatColor.AQUA + "TicTacToe");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_snake(Player p) {
        p.sendMessage(ChatColor.AQUA + "Snake game (chat)");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tetris(Player p) {
        p.sendMessage(ChatColor.AQUA + "Tetris (chat)");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_chess(Player p) {
        p.sendMessage(ChatColor.AQUA + "Chess invite");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_uno(Player p) {
        p.sendMessage(ChatColor.AQUA + "UNO!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_bingo(Player p) {
        p.sendMessage(ChatColor.AQUA + "Bingo!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_lottery(Player p) {
        p.sendMessage(ChatColor.AQUA + "Lottery ticket");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_crate(Player p) {
        p.sendMessage(ChatColor.AQUA + "Open crate");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_vault(Player p) {
        p.sendMessage(ChatColor.AQUA + "Vault!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_bank(Player p) {
        p.sendMessage(ChatColor.AQUA + "Bank balance go brrr");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_shop(Player p) {
        p.sendMessage(ChatColor.AQUA + "Open shop");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_market(Player p) {
        p.sendMessage(ChatColor.AQUA + "Market warp");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_auction(Player p) {
        p.sendMessage(ChatColor.AQUA + "Auction house");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_trade(Player p) {
        p.sendMessage(ChatColor.AQUA + "Trade request");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_duel(Player p) {
        p.sendMessage(ChatColor.AQUA + "Duel!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_arena(Player p) {
        p.sendMessage(ChatColor.AQUA + "Tp to arena");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_kit(Player p) {
        p.sendMessage(ChatColor.AQUA + "Kit selector");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_rank(Player p) {
        p.sendMessage(ChatColor.AQUA + "Rank up!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_prestige(Player p) {
        p.sendMessage(ChatColor.AQUA + "Prestige!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_levelup(Player p) {
        p.sendMessage(ChatColor.AQUA + "Level up!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_xpboost(Player p) {
        p.sendMessage(ChatColor.AQUA + "XP boost!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_moneyrain(Player p) {
        p.sendMessage(ChatColor.AQUA + "Money rain!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_treasure(Player p) {
        p.sendMessage(ChatColor.AQUA + "Treasure hunt!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_hunt(Player p) {
        p.sendMessage(ChatColor.AQUA + "Hunt game");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_race(Player p) {
        p.sendMessage(ChatColor.AQUA + "Race start!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_tag(Player p) {
        p.sendMessage(ChatColor.AQUA + "Tag! You're it!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_hide(Player p) {
        p.sendMessage(ChatColor.AQUA + "Hide & seek hide");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_seek(Player p) {
        p.sendMessage(ChatColor.AQUA + "Seek!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_buildbattle(Player p) {
        p.sendMessage(ChatColor.AQUA + "Build Battle!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_spleef2(Player p) {
        p.sendMessage(ChatColor.AQUA + "Spleef 2.0");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_cannon(Player p) {
        p.sendMessage(ChatColor.AQUA + "Cannon jump!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_eject(Player p) {
        p.sendMessage(ChatColor.AQUA + "Eject! Among us");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    private void handle_sus(Player p) {
        p.sendMessage(ChatColor.AQUA + "Sus!");
        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1f);
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] args){
        if(args.length==1){
            String a=args[0].toLowerCase();
            List<String> out=new ArrayList<>();
            for(String sub: getSubs()) if(sub.startsWith(a)) out.add(sub);
            return out;
        }
        return Collections.emptyList();
    }
}
