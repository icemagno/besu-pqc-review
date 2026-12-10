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

/** Direct (coupled) Falcon-512 signer backed by liboqs. */
public class FalconSigner {

  /** liboqs algorithm name. */
  public static final String ALGORITHM = "Falcon-512";

  /** Falcon-512 public key length in bytes. */
  public static final int PUBLIC_KEY_LENGTH = 897;

  /** Falcon-512 maximum signature length in bytes (signatures have variable length). */
  public static final int MAX_SIGNATURE_LENGTH = 752;

  private final Signature oqsSignature;
  private final Bytes publicKey;

  /** Creates a signer with a freshly generated Falcon-512 key pair. */
  public FalconSigner() {
    this.oqsSignature = new Signature(ALGORITHM);
    this.publicKey = Bytes.wrap(oqsSignature.generate_keypair());
  }

  /**
   * Returns the public key of this signer.
   *
   * @return the Falcon-512 public key
   */
  public Bytes getPublicKey() {
    return publicKey;
  }

  /**
   * Signs a 32-byte message.
   *
   * @param message the message
   * @return the Falcon-512 signature
   */
  public Bytes sign(final Bytes32 message) {
    return Bytes.wrap(oqsSignature.sign(message.toArrayUnsafe()));
  }
}
