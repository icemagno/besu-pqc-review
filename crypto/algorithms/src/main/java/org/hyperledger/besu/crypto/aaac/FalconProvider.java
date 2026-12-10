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
import org.openquantumsafe.Signature;

/** Falcon-512 provider backed by liboqs (variable-length signatures). */
public class FalconProvider implements PqcSignatureProvider {

  private static final String ALGORITHM = "Falcon-512";

  /** Default constructor (required by ServiceLoader). */
  public FalconProvider() {}

  @Override
  public String algorithm() {
    return ALGORITHM;
  }

  @Override
  public int publicKeyLength() {
    return 897;
  }

  @Override
  public int minSignatureLength() {
    return 1;
  }

  @Override
  public int maxSignatureLength() {
    return 752;
  }

  @Override
  public Signer newSigner() {
    final Signature oqsSignature = new Signature(ALGORITHM);
    final Bytes publicKey = Bytes.wrap(oqsSignature.generate_keypair());
    return new Signer() {
      @Override
      public Bytes publicKey() {
        return publicKey;
      }

      @Override
      public Bytes sign(final Bytes32 message) {
        return Bytes.wrap(oqsSignature.sign(message.toArrayUnsafe()));
      }
    };
  }

  @Override
  public boolean verify(final Bytes32 message, final Bytes signature, final Bytes publicKey) {
    return new Signature(ALGORITHM)
        .verify(message.toArrayUnsafe(), signature.toArrayUnsafe(), publicKey.toArrayUnsafe());
  }
}
