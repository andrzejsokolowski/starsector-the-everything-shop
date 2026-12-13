package theeverythingshop.world.submarkets;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.campaign.SpecialItemSpecAPI;

/**
 * 1.3.0 (the author: "It would be nice if I could find all of the furniture there, as well as all of the special items
 * that we may make in this mod. So we probably want a new station."): every Landlordsector item (its ids start with
 * "lls_": the furniture and anything it adds later), 999 of each, on the Home Furnishings station. Only with
 * Landlordsector on.
 */
public class HomeFurnishings extends TreasuryShopBase {

    /** Landlordsector's item id prefix. */
    public static final String PREFIX = "lls_";

    @Override
    protected void addStock(CargoAPI cargo) {
        for (SpecialItemSpecAPI spec : Global.getSettings().getAllSpecialItemSpecs()) {
            if (spec.getId() == null || !spec.getId().startsWith(PREFIX)) continue;
            try {
                cargo.addSpecial(new SpecialItemData(spec.getId(), null), STOCK);
            } catch (Throwable t) {
                log.warn("Skipping special item " + spec.getId(), t);
                cargo.removeEmptyStacks();
            }
        }
    }

    @Override
    protected String getDisplayName() {
        return "Furniture";
    }
}
