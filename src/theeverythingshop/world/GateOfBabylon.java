package theeverythingshop.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.intel.deciv.DecivTracker;
import com.fs.starfarer.api.impl.campaign.procgen.NebulaEditor;
import com.fs.starfarer.api.impl.campaign.procgen.ProcgenUsedNames;
import com.fs.starfarer.api.impl.campaign.procgen.StarAge;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.terrain.BaseRingTerrain;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.impl.campaign.terrain.MagneticFieldTerrainPlugin;
import com.fs.starfarer.api.impl.campaign.terrain.StarCoronaTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import theeverythingshop.compat.ExiledSectorCompat;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.Random;

import static theeverythingshop.EverythingShopModPlugin.SYSTEM_LOC;
import static theeverythingshop.EverythingShopModPlugin.SYSTEM_NAME;

/**
 * The Gate of Babylon: a nebula hidden in hyperspace with ten shop stations on one ring.
 * Generated once, for a new game.
 */
public class GateOfBabylon {
    public static final float SYSTEM_ROTATION_PERIOD = 2000f;
    public static final String TREASURY_ID = "tes_treasury";
    public static final String ROGUELIKE_ID = "tes_roguelike";
    public static final float STATION_RADIUS = 2000f;
    /** The Treasury circles the jump point, which sits in the middle of the nebula. */
    public static final float TREASURY_RADIUS = 450f;

    private static void createRoguelikeStation(StarSystemAPI system, SectorEntityToken center) {
        createMallStation(system, center, ROGUELIKE_ID, "station_side04", "RogueLike Shop", 20f, STATION_RADIUS);
    }

    /** 1.3.0: Landlordsector's furniture and items, between Elite Vessels and General Trade. */
    public static final String FURNISHINGS_ID = "tes_furnishings";
    /** Landlordsector's mod id. */
    public static final String LANDLORDSECTOR = "landlordsector";

    public static boolean landlordsectorOn() {
        try {
            return Global.getSettings().getModManager().isModEnabled(LANDLORDSECTOR);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void createFurnishingsStation(StarSystemAPI system, SectorEntityToken center) {
        createMallStation(system, center, FURNISHINGS_ID, "station_midline3", "Home Furnishings", 60f, STATION_RADIUS);
    }

    /**
     * Brings a Gate of Babylon from an older version up to date: The Treasury moves next to the
     * jump point, the RogueLike Shop is built when Exiled Sector is on, and no station keeps an
     * open or black market. Safe to run on every load.
     */
    public static void updateExistingSystem() {
        StarSystemAPI system = Global.getSector().getStarSystem(SYSTEM_NAME);
        if (system == null || system.getCenter() == null) {
            return;
        }
        SectorEntityToken center = system.getCenter();

        SectorEntityToken treasury = system.getEntityById(TREASURY_ID);
        if (treasury != null
                && Misc.getDistance(treasury.getLocation(), center.getLocation()) > TREASURY_RADIUS * 2f) {
            treasury.setCircularOrbitWithSpin(center, 0f, TREASURY_RADIUS, SYSTEM_ROTATION_PERIOD, 10f, 20f);
        }

        if (system.getEntityById(ROGUELIKE_ID) == null && ExiledSectorCompat.isAvailable()) {
            createRoguelikeStation(system, center);
        }
        // 1.3.0: Home Furnishings, built when Landlordsector is on (like the RogueLike Shop with Exiled Sector).
        if (system.getEntityById(FURNISHINGS_ID) == null && landlordsectorOn()) {
            createFurnishingsStation(system, center);
        }

        for (SectorEntityToken entity : system.getAllEntities()) {
            MarketAPI market = entity.getMarket();
            if (market == null || entity.getId() == null || !entity.getId().startsWith("tes_")) {
                continue;
            }
            if (market.hasSubmarket(Submarkets.SUBMARKET_OPEN)) {
                market.removeSubmarket(Submarkets.SUBMARKET_OPEN);
            }
            if (market.hasSubmarket(Submarkets.SUBMARKET_BLACK)) {
                market.removeSubmarket(Submarkets.SUBMARKET_BLACK);
            }
        }
    }

    public static void generateGreatMallSystem() {
        String name = SYSTEM_NAME;
        StarSystemAPI system = Global.getSector().createStarSystem(name);
        system.setType(StarSystemGenerator.StarSystemType.NEBULA);
        system.setAge(StarAge.OLD);
        system.getLocation().set(SYSTEM_LOC);
        ProcgenUsedNames.notifyUsed(name);

        // temporarily create a "star" (needed for some things)
        PlanetAPI star = system.initStar("tes_mall_center", "nebula_center_old", 0, 0);
        star.setSkipForJumpPointAutoGen(true);
        star.addTag(Tags.AMBIENT_LS);
        StarSystemGenerator.addSystemwideNebula(system, StarAge.OLD);

        // jump point
        JumpPointAPI jumpPoint = Global.getFactory().createJumpPoint("tes_mall_jump", "Gate of Babylon Entrance");
        jumpPoint.setStandardWormholeToHyperspaceVisual();
        jumpPoint.setFixedLocation(0, 0);
        system.addEntity(jumpPoint);

        // remove the star
        system.removeEntity(star);
        StarCoronaTerrainPlugin coronaPlugin = Misc.getCoronaFor(star);
        if (coronaPlugin != null) {
            system.removeEntity(coronaPlugin.getEntity());
        }
        system.setStar(null);
        SectorEntityToken center = system.initNonStarCenter();
        center.addTag(Tags.AMBIENT_LS);
        //jumpPoint.setCircularOrbit(center, 270, 2000, SYSTEM_ROTATION_PERIOD);

        system.autogenerateHyperspaceJumpPoints(true, false);

        system.setStar(star);

        SectorEntityToken aurora = system.addTerrain(Terrain.MAGNETIC_FIELD,
                new MagneticFieldTerrainPlugin.MagneticFieldParams(200f, 1200, center, 1150f, 1400f,
                        new Color(150, 30, 50, 30),
                        1f, // Вероятность авроры (всегда включена)

                        new Color(180, 110, 50, 130),
                        new Color(220, 150, 60, 150),
                        new Color(255, 200, 80, 190),
                        new Color(255, 240, 120, 240),
                        new Color(255, 180, 60, 255),

                        new Color(200, 90, 40),
                        new Color(120, 90, 30)
                ));
        aurora.setCircularOrbit(center, 0, 0, 100);

        system.addRingBand(center, "misc", "rings_dust0", 256f, 0, new Color(255, 200, 100, 150), 256f, 1200f, SYSTEM_ROTATION_PERIOD);

        SectorEntityToken visualRing = system.addTerrain(Terrain.RING,
                new BaseRingTerrain.RingParams(256, 1200, null, "System Belt"));
        visualRing.setCircularOrbit(center, 0, 0, SYSTEM_ROTATION_PERIOD);

        // Stations sit on a clean orbit ring clear of the dust band / magnetic field
        // (those are clustered around radius 1200), so the sprites are actually visible.
        // Nine stations 40 degrees apart, the RogueLike Shop between the first two, and
        // The Treasury in the middle, next to the jump point.
        float stationRadius = STATION_RADIUS;
        createMallStation(system, center, TREASURY_ID, "station_side05", "The Treasury", 0f, TREASURY_RADIUS);
        createMallStation(system, center, "tes_ai_store", "station_hightech3", "[REDACTED]", 0f, stationRadius);
        if (ExiledSectorCompat.isAvailable()) {
            createRoguelikeStation(system, center);
        }
        if (landlordsectorOn()) {
            createFurnishingsStation(system, center);
        }
        createMallStation(system, center, "tes_elite_store", "station_midline3", "Elite Vessels", 40f, stationRadius);
        createMallStation(system, center, "tes_general_store", "station_lowtech3", "General Trade", 80f, stationRadius);
        createMallStation(system, center, "tes_ai_ship_procurement", "station_hightech3", "AI Ship Procurement Station", 120f, stationRadius);
        createMallStation(system, center, "tes_ship_procurement", "station_lowtech3", "Ship Procurement Station", 160f, stationRadius);
        createMallStation(system, center, "tes_weap_ballistic", "station_lowtech3", "Ballistic Arsenal", 200f, stationRadius);
        createMallStation(system, center, "tes_weap_energy", "station_hightech3", "Energy Arsenal", 240f, stationRadius);
        createMallStation(system, center, "tes_weap_missile", "station_midline3", "Missile Arsenal", 280f, stationRadius);
        createMallStation(system, center, "tes_fighter_store", "station_midline3", "Fighter Hangar", 320f, stationRadius);

        // Comm Relay
        SectorEntityToken relay = system.addCustomEntity("tes_mall_relay", null, Entities.COMM_RELAY_MAKESHIFT, Factions.INDEPENDENT);
        relay.setCircularOrbitPointingDown(center, 150f, 3500f, SYSTEM_ROTATION_PERIOD);

        // Gate
        SectorEntityToken gate = system.addCustomEntity("tes_mall_gate", "Ancient Gate", "inactive_gate", null);
        gate.setCircularOrbit(center, 270f, 3500f, SYSTEM_ROTATION_PERIOD);

        // Abandoned Station
        SectorEntityToken storage = system.addCustomEntity("tes_mall_storage", "Gate Maintenance Station", "station_mining00", Factions.NEUTRAL);
        storage.setCircularOrbitPointingDown(gate, 0, 300, 40f);
        storage.getMemoryWithoutUpdate().set("$abandonedStation", true);
        Misc.setAbandonedStationMarket("tes_mall_storage_market", storage);

        //Add secret Loot
        spawnOuterCaches(system);
        spawnOmegaCaches(system);

        // do it last to ensure correct naming of the system
        system.setBaseName(name);
    }

    public static void spawnOuterCaches(StarSystemAPI system) {
        Random random = new Random(getStartingSeed());

        WeightedRandomPicker<String> cacheTypes = new WeightedRandomPicker<String>(random);
        cacheTypes.add(Entities.WEAPONS_CACHE_REMNANT, 4f);
        cacheTypes.add(Entities.WEAPONS_CACHE_SMALL_REMNANT, 10f);
        cacheTypes.add(Entities.SUPPLY_CACHE, 4f);
        cacheTypes.add(Entities.SUPPLY_CACHE_SMALL, 10f);
        cacheTypes.add(Entities.EQUIPMENT_CACHE, 4f);
        cacheTypes.add(Entities.EQUIPMENT_CACHE_SMALL, 10f);

        int numCaches = 14;
        float minRadius = 10000f;
        float maxRadius = 15000f;
        float angleStep = 360f / numCaches;

        for (int i = 0; i < numCaches; i++) {
            String type = cacheTypes.pick();

            float angle = (i * angleStep) + (random.nextFloat() * angleStep);
            float radius = minRadius + (random.nextFloat() * (maxRadius - minRadius));
            Vector2f pos = Misc.getUnitVectorAtDegreeAngle(angle);
            pos.scale(radius);

            SectorEntityToken cache = BaseThemeGenerator.addSalvageEntity(system, type, Factions.NEUTRAL);

            cache.getLocation().set(pos.x, pos.y);

            cache.setDiscoverable(true);

            float orbitDays = radius / 5f;
            cache.setCircularOrbit(system.getCenter(), angle, radius, orbitDays);
        }
    }

    public static void spawnOmegaCaches(StarSystemAPI system) {
        Random random = new Random(getStartingSeed());

        int numCaches = 3;
        float minRadius = 17500f;
        float maxRadius = 20000f;
        float angleStep = 360f / numCaches;

        for (int i = 0; i < numCaches; i++) {
            String type = Entities.ALPHA_SITE_WEAPONS_CACHE;

            float angle = (i * angleStep) + (random.nextFloat() * angleStep);
            float radius = minRadius + (random.nextFloat() * (maxRadius - minRadius));
            Vector2f pos = Misc.getUnitVectorAtDegreeAngle(angle);
            pos.scale(radius);

            SectorEntityToken cache = BaseThemeGenerator.addSalvageEntity(system, type, Factions.NEUTRAL);

            cache.getLocation().set(pos.x, pos.y);

            cache.setDiscoverable(true);

            float orbitDays = radius / 5f;
            cache.setCircularOrbit(system.getCenter(), angle, radius, orbitDays);
        }
    }

    public static void createMallStation(StarSystemAPI system, SectorEntityToken center, String id, String type, String name, float angle, float radius) {
        SectorEntityToken station = system.addCustomEntity(id, name, type, Factions.NEUTRAL);

        // Direct angle-based orbit
        station.setCircularOrbitWithSpin(center, angle, radius, SYSTEM_ROTATION_PERIOD, 10f, 20f);

        // Market Setup
        MarketAPI market = Global.getFactory().createMarket(id + "_market", name, 3);
        market.setSize(3);
        market.setHidden(false);

        market.setFactionId(Factions.INDEPENDENT);
        market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

        market.setEconGroup(null);
        market.getMemoryWithoutUpdate().set(DecivTracker.NO_DECIV_KEY, true); // Prevents the mall from dying
        market.getMemoryWithoutUpdate().set("$nex_uninvadable", true);

        market.addCondition(Conditions.POPULATION_3);
        market.addIndustry(Industries.POPULATION);
        market.addIndustry(Industries.SPACEPORT);
        market.addIndustry(Industries.PATROLHQ);

        // No open or black market: the shops are the stations' own submarkets
        market.addSubmarket(Submarkets.SUBMARKET_STORAGE);

        market.setInvalidMissionTarget(true);
        market.addTag(Tags.MARKET_NO_OFFICER_SPAWN);

        market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

        market.setPrimaryEntity(station);
        station.setMarket(market);
        station.setFaction(Factions.INDEPENDENT);

        market.reapplyIndustries();
        Global.getSector().getEconomy().addMarket(market, true);
    }

    // Stations
    //OLD Corridor Like layout
        /*
        createMallStation(system, center, "tes_mall_store_1", "station_mining00", "Gunman Inc", -600f, 1200f); //Guns and Pirate Market
        createMallStation(system, center, "tes_mall_store_2", "station_side04", "REDACTED psst", -750f, 0f); //AI Ships
        createMallStation(system, center, "tes_mall_store_3", "station_mining00", "Vacant Store 3", -600f, -1200f); //Faction Roulette
        createMallStation(system, center, "tes_mall_store_4", "station_mining00", "Vacant Store 4", 600f, 1200f);
        createMallStation(system, center, "tes_mall_store_5", "station_side04", "Excelsior", 750f, 0f); //XIV and Lions Guard
        createMallStation(system, center, "tes_mall_store_6", "station_mining00", "Vacant Store 6", 600f, -1200f);
        */

    /*private static void createMallStation(StarSystemAPI system, SectorEntityToken center, String id, String type, String name, float x, float y) {
        // Physical Entity
        SectorEntityToken station = system.addCustomEntity(id, name, type, Factions.NEUTRAL);
        float angle = (float) Math.toDegrees(Math.atan2(y, x));
        float radius = (float) Math.sqrt(x * x + y * y);
        station.setCircularOrbitWithSpin(center, angle, radius, SYSTEM_ROTATION_PERIOD, 10f, 20f);

        // Market Setup
        MarketAPI market = Global.getFactory().createMarket(id + "_market", name, 3);
        market.setSize(3);
        market.setHidden(false);

        market.setFactionId(Factions.INDEPENDENT);
        market.setSurveyLevel(MarketAPI.SurveyLevel.FULL);

        market.setEconGroup(market.getId());
        market.getMemoryWithoutUpdate().set(DecivTracker.NO_DECIV_KEY, true); // Prevents the mall from dying
        market.getMemoryWithoutUpdate().set("$nex_uninvadable", true);

        market.addCondition(Conditions.POPULATION_3);
        market.addIndustry(Industries.POPULATION);
        market.addIndustry(Industries.SPACEPORT);
        market.addIndustry(Industries.MILITARYBASE);

        //market.addSubmarket(Submarkets.SUBMARKET_OPEN);
        //market.addSubmarket(Submarkets.SUBMARKET_BLACK);
        market.addSubmarket(Submarkets.SUBMARKET_STORAGE);

        market.setInvalidMissionTarget(true);
        market.addTag(Tags.MARKET_NO_OFFICER_SPAWN);

        // Tariff setup like Pirate Base
        market.getTariff().modifyFlat("default_tariff", market.getFaction().getTariffFraction());

        // 3. Linkage
        market.setPrimaryEntity(station);
        station.setMarket(market);
        station.setFaction(Factions.INDEPENDENT);

        // Finalize
        market.reapplyIndustries();
        Global.getSector().getEconomy().addMarket(market, true);
    }*/

    public static void validateLocation(SectorAPI sector, StarSystemAPI system, Vector2f startLoc) {
        Random random = new Random(getStartingSeed());
        float minDist = 150;

        try_again:
        for (int i = 0; i < 100; i++) {
            Vector2f loc = new Vector2f(startLoc);
            if (i > 0) {
                Vector2f mod = new Vector2f(0, 150f * i);
                mod = VectorUtils.rotate(mod, random.nextFloat() * 360f);
                loc.x += mod.x;
                loc.y += mod.y;
            }

            for (StarSystemAPI sys : sector.getStarSystems()) {
                if (sys == system) continue;

                float otherRadius = sys.getMaxRadiusInHyperspace();
                if (MathUtils.getDistance(sys.getLocation(), loc) < minDist + otherRadius) {
                    continue try_again;
                }
            }
            system.getLocation().set(loc.x, loc.y);
            break;
        }

        clearDeepHyper(system.getHyperspaceAnchor(), 400f);
    }

    private static long getStartingSeed() {
        // 1.3.0: a game started without a seed string (or one with no digits) used to crash here.
        String seed = Global.getSector().getSeedString();
        String digits = seed == null ? "" : seed.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return seed == null ? 0L : seed.hashCode();
        if (digits.length() > 18) digits = digits.substring(0, 18);
        return Long.parseLong(digits);
    }

    private static void clearDeepHyper(SectorEntityToken entity, float radius) {

        HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
        NebulaEditor editor = new NebulaEditor(plugin);
        float minRadius = plugin.getTileSize() * 2f;
        clearDeepHyper(entity, radius, minRadius, editor);
    }

    private static void clearDeepHyper(SectorEntityToken entity, float radius, float minRadius, NebulaEditor editor) {
        editor.clearArc(entity.getLocation().x, entity.getLocation().y, 0, radius + minRadius * 0.5f, 0, 360f);
        editor.clearArc(entity.getLocation().x, entity.getLocation().y, 0, radius + minRadius, 0, 360f, 0.25f);
    }
}