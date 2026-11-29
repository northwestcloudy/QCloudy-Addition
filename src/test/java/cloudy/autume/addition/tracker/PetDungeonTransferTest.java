package cloudy.autume.addition.tracker;

import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class PetDungeonTransferTest {
    private static final List<String> PET_WIDGET = List.of("Pet:", "[Lvl 100] Baby Yeti", "MAX LEVEL");
    private static final String AUTO = "Autopet equipped your [Lvl 91] Spirit! VIEW RULE";
    private static final List<String> DUNGEON_TAB = List.of("Players (5)", "Archer", "Dungeon Stats");

    @BeforeEach
    void clear() {
        PetTracker.reset();
        PetSkinTracker.reset();
    }

    @Test
    void persistsAcrossSkyBlockTransferWithoutPetWidget() {
        PetTracker.updateContext(true, false, false, 1);
        PetTracker.observeProfile("Apple");
        PetTracker.updateFromTab(PET_WIDGET, List.of(), 2);
        var original = PetTracker.current();
        assertNotNull(original);
        PetTracker.updateContext(false, false, false, 3);
        PetTracker.updateContext(true, false, false, 4);
        PetTracker.updateFromTab(DUNGEON_TAB, List.of(), 5);
        assertSame(original, PetTracker.current());
        PetTracker.observeProfile("APPLE");
        assertSame(original, PetTracker.current());
    }

    @Test
    void bufferedAutopetInTransferReplacesOldPetAfterContextIsConfirmed() {
        PetTracker.updateContext(true, false, false, 1);
        PetTracker.updateFromTab(PET_WIDGET, List.of(), 2);
        PetTracker.updateContext(false, false, false, 3);
        PetTracker.acceptSystemMessage(AUTO, false, false, false, 4);
        assertEquals("Baby Yeti", PetTracker.current().name());
        PetTracker.updateContext(true, false, false, 5);
        assertEquals("Spirit", PetTracker.current().name());
        assertEquals("91", PetTracker.current().level());
    }

    @Test
    void coldStartCanUseConfirmedHypixelAutopetButNeverUnrelatedMessages() {
        PetTracker.acceptSystemMessage(AUTO, false, false, false, 1);
        PetTracker.updateContext(true, false, false, 2);
        assertNull(PetTracker.current());
        PetTracker.reset();
        PetTracker.acceptSystemMessage(AUTO, false, true, false, 3);
        PetTracker.updateContext(true, false, false, 4);
        assertEquals("Spirit", PetTracker.current().name());
    }

    @Test
    void staleAndNonSkyBlockHandoffsDoNotSetActivePet() {
        PetTracker.acceptSystemMessage(AUTO, false, true, false, 1);
        PetTracker.updateContext(true, false, false, TimeUnit.SECONDS.toNanos(16));
        assertNull(PetTracker.current());
        PetTracker.acceptSystemMessage(AUTO, false, true, true, 20);
        PetTracker.updateContext(true, false, false, 21);
        assertNull(PetTracker.current());
        PetTracker.acceptSystemMessage(AUTO, true, true, false, 22);
        PetTracker.updateContext(false, true, false, 23);
        assertNull(PetTracker.current());
    }

    @Test
    void explicitlyDifferentProfileRiftAndDisconnectClearState() {
        PetTracker.updateContext(true, false, false, 1);
        PetTracker.observeProfile("Apple");
        PetTracker.acceptSystemMessage(AUTO, true, true, false, 2);
        PetTracker.observeProfile("Pear");
        assertNull(PetTracker.current());
        PetTracker.updateFromTab(PET_WIDGET, List.of(), 3);
        assertNotNull(PetTracker.current());
        PetTracker.updateContext(true, false, true, 4);
        assertNull(PetTracker.current());
        PetTracker.acceptSystemMessage("You summoned your Rift Ferret!", true, true, false, 5);
        PetTracker.updateContext(true, false, false, 6);
        assertNull(PetTracker.current());
        PetTracker.acceptSystemMessage(AUTO, false, true, false, 7);
        PetTracker.reset();
        PetTracker.updateContext(true, false, false, 8);
        assertNull(PetTracker.current());
    }

    @Test
    void latestTransferMessageWinsAndTemporaryStaleTabDoesNotResurrectPet() {
        PetTracker.acceptSystemMessage(AUTO, false, true, false, 1);
        PetTracker.acceptSystemMessage("You despawned your Spirit!", false, true, false, 2);
        PetTracker.updateContext(true, false, false, 3);
        assertNull(PetTracker.current());
        PetTracker.updateFromTab(PET_WIDGET, List.of(), 4);
        assertNull(PetTracker.current());
        PetTracker.updateFromTab(PET_WIDGET, List.of(), TimeUnit.SECONDS.toNanos(5));
        assertEquals("Baby Yeti", PetTracker.current().name());
        PetTracker.updateFromTab(List.of("Pet:", "No pet selected"), List.of(), TimeUnit.SECONDS.toNanos(6));
        assertNull(PetTracker.current());
    }

    @Test
    void activePetsMenuCanEstablishIdentityWithoutTabOrPriorSnapshot() {
        var info = PetSkinTracker.parsePetInfoJson(
                "{\"type\":\"GOLDEN_DRAGON\",\"active\":true,\"tier\":\"LEGENDARY\",\"exp\":998731.5,\"uuid\":\"abc123\"}");
        assertNull(PetTracker.current());
        assertTrue(PetTracker.observeActiveMenu(Component.literal("[Lvl 104] Golden Dragon"), info));
        var pet = PetTracker.current();
        assertEquals("Golden Dragon", pet.name());
        assertEquals("104", pet.level());
        assertEquals("998731.5", pet.currentXp());
        assertEquals(PetTier.LEGENDARY, pet.tier());
        assertEquals("abc123", pet.instanceId());
    }

    @Test
    void menuRecognizesRealPaginationAndSearchButNotShopsAndSettings() {
        for (String title : List.of("Pets", "(1/3) Pets", "Pets (1/3)", "Pets: \"e\" (1/2)", "(6/6) Pets: \"e\"")) {
            assertTrue(PetSkinTracker.isPetsMenu(title), title);
        }
        for (String title : List.of("Pets Shop", "Pets Settings", "Other Pets", "Autopet", "Pet Rules")) {
            assertFalse(PetSkinTracker.isPetsMenu(title), title);
        }
    }
}
