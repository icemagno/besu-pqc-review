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

import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Crypto-SPI registry and Evolutionary Compatibility policy. Providers are discovered with {@link
 * ServiceLoader}; an algorithm can be activated only if it is in {@code capabilities ∩ policy}.
 */
public final class PqcProviderRegistry {

  private static final Map<String, PqcSignatureProvider> CAPABILITIES = loadProviders();
  private static Set<String> policy = CAPABILITIES.keySet();
  private static PqcSignatureProvider active = null;

  private PqcProviderRegistry() {}

  private static Map<String, PqcSignatureProvider> loadProviders() {
    final Map<String, PqcSignatureProvider> providers = new TreeMap<>();
    ServiceLoader.load(PqcSignatureProvider.class, PqcProviderRegistry.class.getClassLoader())
        .forEach(provider -> providers.put(provider.algorithm(), provider));
    return providers;
  }

  /**
   * Algorithms supported by this node (capabilities).
   *
   * @return the supported algorithm names
   */
  public static Set<String> capabilities() {
    return CAPABILITIES.keySet();
  }

  /**
   * Restricts the algorithms admitted by the current policy.
   *
   * @param allowedAlgorithms the algorithms allowed by the policy
   */
  public static void setPolicy(final Set<String> allowedAlgorithms) {
    policy = Set.copyOf(allowedAlgorithms);
  }

  /**
   * Algorithms that can be activated: capabilities ∩ policy.
   *
   * @return the admissible algorithm names
   */
  public static Set<String> admissible() {
    return CAPABILITIES.keySet().stream()
        .filter(policy::contains)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  /**
   * Activates an admissible algorithm.
   *
   * @param algorithm the algorithm name
   * @throws IllegalArgumentException if the algorithm is not admissible
   */
  public static void activate(final String algorithm) {
    if (!admissible().contains(algorithm)) {
      throw new IllegalArgumentException(
          "Algorithm " + algorithm + " is not admissible (admissible: " + admissible() + ")");
    }
    active = CAPABILITIES.get(algorithm);
  }

  /** Deactivates post-quantum evidence and restores the default policy. */
  public static void deactivate() {
    active = null;
    policy = CAPABILITIES.keySet();
  }

  /**
   * The active provider, if any.
   *
   * @return the active provider
   */
  public static Optional<PqcSignatureProvider> active() {
    return Optional.ofNullable(active);
  }
}
