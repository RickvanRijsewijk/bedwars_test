package nl.endor4ever.bedwars_test;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Zet advancements uit: voor bedwars hebben ze geen nut. Door elke stap (criterium) van een
 * advancement te blokkeren wordt er nooit een advancement behaald, dus geen meldingen
 * rechtsboven en geen "has made the advancement"-berichten in de chat.
 */
public class AdvancementListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCriterionGrant(PlayerAdvancementCriterionGrantEvent event) {
        event.setCancelled(true);
    }
}
