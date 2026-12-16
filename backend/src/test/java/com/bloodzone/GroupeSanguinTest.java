package com.bloodzone;

import com.bloodzone.entity.enums.GroupeSanguin;
import org.junit.jupiter.api.Test;

import static com.bloodzone.entity.enums.GroupeSanguin.*;
import static org.assertj.core.api.Assertions.assertThat;

class GroupeSanguinTest {

    @Test
    void compatibilites() {
        assertThat(O_NEGATIF.receveursCompatibles()).containsExactlyInAnyOrder(GroupeSanguin.values());
        assertThat(AB_POSITIF.donneursCompatibles()).containsExactlyInAnyOrder(GroupeSanguin.values());
        assertThat(O_POSITIF.donneursCompatibles()).containsExactlyInAnyOrder(O_POSITIF, O_NEGATIF);
        assertThat(A_NEGATIF.donneursCompatibles()).containsExactlyInAnyOrder(A_NEGATIF, O_NEGATIF);
        assertThat(B_POSITIF.receveursCompatibles()).containsExactlyInAnyOrder(B_POSITIF, AB_POSITIF);
    }
}
