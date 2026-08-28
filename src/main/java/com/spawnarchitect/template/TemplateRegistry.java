package com.spawnarchitect.template;

import java.util.*;

public class TemplateRegistry {

    private static final Map<String, SpawnTemplate> templates = new LinkedHashMap<>();

    public static void registerAll() {
        register(new KingdomTemplate());
        register(new ModernTemplate());
        register(new MedievalTemplate());
        register(new FantasyTemplate());
        register(new FuturisticTemplate());
        register(new NatureTemplate());
        register(new DesertTemplate());
        register(new WinterTemplate());
        register(new SamuraiTemplate());
        register(new SteampunkTemplate());
        register(new UnderwaterTemplate());
        register(new VoidTemplate());
        register(new SkyTemplate());
        register(new AztecTemplate());
        register(new MinimalistTemplate());
        // 15 new — total 30
        register(new PirateTemplate());
        register(new CandyTemplate());
        register(new CyberTemplate());
        register(new FarmTemplate());
        register(new AirportTemplate());
        register(new PrisonTemplate());
        register(new SpaceTemplate());
        register(new JungleTemplate());
        register(new WesternTemplate());
        register(new HalloweenTemplate());
        register(new VolcanoTemplate());
        register(new SakuraTemplate());
        register(new MushroomTemplate());
        register(new IceCastleTemplate());
        register(new HarborTemplate());
        // 70 more — total 100 (Low 20 + Massive 25 + Gigantic 25)
        register(new LowVillageTemplate());
        register(new LowDesertTemplate());
        register(new LowSnowTemplate());
        register(new LowSkyTemplate());
        register(new LowForestTemplate());
        register(new LowBeachTemplate());
        register(new LowSwampTemplate());
        register(new LowMountainTemplate());
        register(new LowCaveTemplate());
        register(new LowGardenTemplate());
        register(new LowHarborMiniTemplate());
        register(new LowCastleMiniTemplate());
        register(new LowModernMiniTemplate());
        register(new LowJapaneseMiniTemplate());
        register(new LowFarmMiniTemplate());
        register(new LowNetherMiniTemplate());
        register(new LowEndMiniTemplate());
        register(new LowCandyMiniTemplate());
        register(new LowPrisonMiniTemplate());
        register(new LowSpaceMiniTemplate());
        register(new MassiveKingdomTemplate());
        register(new MassiveModernTemplate());
        register(new MassiveMedievalTemplate());
        register(new MassiveFantasyTemplate());
        register(new MassiveFuturisticTemplate());
        register(new MassiveNatureTemplate());
        register(new MassiveDesertCityTemplate());
        register(new MassiveWinterCityTemplate());
        register(new MassiveSamuraiCityTemplate());
        register(new MassiveSteampunkCityTemplate());
        register(new MassiveUnderwaterCityTemplate());
        register(new MassiveVoidFortressTemplate());
        register(new MassiveSkyPalaceTemplate());
        register(new MassiveAztecEmpireTemplate());
        register(new MassivePirateEmpireTemplate());
        register(new MassiveCandyEmpireTemplate());
        register(new MassiveCyberEmpireTemplate());
        register(new MassiveFarmEmpireTemplate());
        register(new MassiveAirportCityTemplate());
        register(new MassivePrisonComplexTemplate());
        register(new MassiveSpacePortTemplate());
        register(new MassiveJungleEmpireTemplate());
        register(new MassiveWesternFrontierTemplate());
        register(new MassiveHalloweenRealmTemplate());
        register(new MassiveVolcanoDominionTemplate());
        register(new GiganticKingdomTemplate());
        register(new GiganticModernTemplate());
        register(new GiganticFantasyTemplate());
        register(new GiganticNatureTemplate());
        register(new GiganticCyberTemplate());
        register(new GiganticSpaceTemplate());
        register(new GiganticOceanTemplate());
        register(new GiganticDesertTemplate());
        register(new GiganticIceWorldTemplate());
        register(new GiganticVolcanoWorldTemplate());
        register(new GiganticJungleWorldTemplate());
        register(new GiganticCityTemplate());
        register(new GiganticHarborWorldTemplate());
        register(new GiganticSkyWorldTemplate());
        register(new GiganticNetherWorldTemplate());
        register(new GiganticEndWorldTemplate());
        register(new GiganticCandyWorldTemplate());
        register(new GiganticSteampunkWorldTemplate());
        register(new GiganticPirateWorldTemplate());
        register(new GiganticFarmWorldTemplate());
        register(new GiganticAirportWorldTemplate());
        register(new GiganticPrisonWorldTemplate());
        register(new GiganticWesternWorldTemplate());
        register(new GiganticSakuraWorldTemplate());
        register(new GiganticMushroomWorldTemplate());
    }

    private static void register(SpawnTemplate t) {
        templates.put(t.getId().toLowerCase(), t);
        templates.put(t.getId().toUpperCase(), t);
        templates.put(t.getId(), t);
    }

    public static SpawnTemplate get(String id) {
        if (id == null) return null;
        return templates.get(id.toLowerCase());
    }

    public static Collection<SpawnTemplate> getAll() {
        // deduplicate by id lower
        Map<String, SpawnTemplate> uniq = new LinkedHashMap<>();
        for (Map.Entry<String, SpawnTemplate> e : templates.entrySet()) {
            String k = e.getKey().toLowerCase();
            if (k.equals(e.getValue().getId().toLowerCase())) uniq.put(k, e.getValue());
        }
        return uniq.values();
    }

    public static List<String> getIds() {
        List<String> ids = new ArrayList<>();
        for (SpawnTemplate t : getAll()) ids.add(t.getId());
        return ids;
    }
}
