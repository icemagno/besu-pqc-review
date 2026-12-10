/*
 * Copyright contributors to Hyperledger Besu.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.hyperledger.besu.crypto.aaac;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class PqcProviderRegistryTest {

  @AfterEach
  public void reset() {
    PqcProviderRegistry.deactivate();
  }

  @Test
  public void providersAreDiscoveredThroughServiceLoader() {
    assertThat(PqcProviderRegistry.capabilities()).contains("ECDSA-secp256k1", "ML-DSA-44");
  }

  @Test
  public void nothingIsActiveByDefault() {
    assertThat(PqcProviderRegistry.active()).isEmpty();
  }

  @Test
  public void admissibleAlgorithmIsActivated() {
    PqcProviderRegistry.activate("ML-DSA-44");
    assertThat(PqcProviderRegistry.active().map(PqcSignatureProvider::algorithm))
        .contains("ML-DSA-44");
  }

  @Test
  public void unsupportedAlgorithmIsRejected() {
    assertThatThrownBy(() -> PqcProviderRegistry.activate("UNKNOWN"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void policyRestrictsAdmissibleAlgorithms() {
    PqcProviderRegistry.setPolicy(Set.of("ECDSA-secp256k1"));
    assertThat(PqcProviderRegistry.admissible()).containsExactly("ECDSA-secp256k1");
    assertThatThrownBy(() -> PqcProviderRegistry.activate("ML-DSA-44"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
