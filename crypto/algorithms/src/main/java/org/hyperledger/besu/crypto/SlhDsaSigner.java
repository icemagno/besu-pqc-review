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
package org.hyperledger.besu.crypto;

import org.apache.tuweni.bytes.Bytes;
import org.apache.tuweni.bytes.Bytes32;
import org.openquantumsafe.Signature;

/** Direct (coupled) SLH_DSA_PURE_SHA2_128F signer backed by liboqs. */
public class SlhDsaSigner {

  /** liboqs algorithm name. */
  public static final String ALGORITHM = "SLH_DSA_PURE_SHA2_128F";

  /** SLH_DSA_PURE_SHA2_128F public key length in bytes. */
  public static final int PUBLIC_KEY_LENGTH = 32;

  /** SLH_DSA_PURE_SHA2_128F signature length in bytes. */
  public static final int SIGNATURE_LENGTH = 17088;

  private final Signature oqsSignature;
  private final Bytes publicKey;

  /** Creates a signer with a freshly generated SLH_DSA_PURE_SHA2_128F key pair. */
  public SlhDsaSigner() {
    this.oqsSignature = new Signature(ALGORITHM);
    this.publicKey = Bytes.wrap(oqsSignature.generate_keypair());
  }

  /**
   * Returns the public key of this signer.
   *
   * @return the SLH_DSA_PURE_SHA2_128F public key
   */
  public Bytes getPublicKey() {
    return publicKey;
  }

  /**
   * Signs a 32-byte message.
   *
   * @param message the message
   * @return the SLH_DSA_PURE_SHA2_128F signature
   */
  public Bytes sign(final Bytes32 message) {
    return Bytes.wrap(oqsSignature.sign(message.toArrayUnsafe()));
  }
}
