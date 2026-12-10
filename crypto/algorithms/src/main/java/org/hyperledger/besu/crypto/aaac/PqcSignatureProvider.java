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

import org.apache.tuweni.bytes.Bytes;
import org.apache.tuweni.bytes.Bytes32;

/**
 * Cryptographic Abstraction Boundary: algorithm-agnostic signature service. Implementations are
 * discovered through {@link java.util.ServiceLoader} (Crypto-SPI).
 */
public interface PqcSignatureProvider {

  /**
   * Algorithm name used for selection (e.g. "ML-DSA-44").
   *
   * @return the algorithm name
   */
  String algorithm();

  /**
   * Public key length in bytes.
   *
   * @return the public key length
   */
  int publicKeyLength();

  /**
   * Minimum signature length in bytes.
   *
   * @return the minimum signature length
   */
  int minSignatureLength();

  /**
   * Maximum signature length in bytes.
   *
   * @return the maximum signature length
   */
  int maxSignatureLength();

  /**
   * Creates a signer with a freshly generated key pair.
   *
   * @return the signer
   */
  Signer newSigner();

  /**
   * Verifies a signature over a 32-byte message.
   *
   * @param message the signed message
   * @param signature the signature
   * @param publicKey the public key
   * @return true if the signature is valid
   */
  boolean verify(Bytes32 message, Bytes signature, Bytes publicKey);

  /** Key-holding signer produced by a provider. */
  interface Signer {

    /**
     * Returns the public key.
     *
     * @return the public key
     */
    Bytes publicKey();

    /**
     * Signs a 32-byte message.
     *
     * @param message the message
     * @return the signature
     */
    Bytes sign(Bytes32 message);
  }
}
