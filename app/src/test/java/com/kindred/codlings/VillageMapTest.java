package com.kindred.codlings;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class VillageMapTest {
  @Test public void everyDestinationHasOneNonoverlappingAccessibleBuilding() {
    Set<String> routes = new HashSet<>();
    for (VillageMap.Place p : VillageMap.PLACES) {
      assertTrue(routes.add(p.key));
      assertTrue(p.left >= 0 && p.top >= 0 && p.right <= 1 && p.bottom <= 1);
      assertTrue((p.right - p.left) * 280 >= 48);
      assertTrue((p.bottom - p.top) * 420 >= 48);
      assertFalse(p.description.isEmpty());
      for (VillageMap.Place q : VillageMap.PLACES) if (p != q)
        assertFalse("Ambiguous building touch region " + p.key + "/" + q.key,
            p.left < q.right && q.left < p.right && p.top < q.bottom && q.top < p.bottom);
    }
    assertEquals(new HashSet<>(Arrays.asList("Sanctuary", "Nursery", "World", "Collection", "Talk", "Genesis")), routes);
  }

  @Test public void relatedRoomsUseTheirBuildingIdentity() {
    assertSame(VillageMap.forPage("Collection"), VillageMap.forPage("Journal"));
    assertSame(VillageMap.forPage("Talk"), VillageMap.forPage("Profile"));
    assertEquals("Nursery", VillageMap.forPage("Nursery").key);
  }
}
