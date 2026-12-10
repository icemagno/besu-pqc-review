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

import org.hyperledger.besu.crypto.KeyPair;
import org.hyperledger.besu.crypto.SignatureAlgorithm;
import org.hyperledger.besu.crypto.SignatureAlgorithmFactory;

import org.apache.tuweni.bytes.Bytes;
import org.apache.tuweni.bytes.Bytes32;

/**
 * Adapter exposing Besu's existing ECDSA (secp256k1) through the {@link PqcSignatureProvider}
 * boundary.
 */
public class ECDSAProvider implements PqcSignatureProvider {

  /** Default constructor (required by ServiceLoader). */
  public ECDSAProvider() {}

  private static SignatureAlgorithm ecdsa() {
    return SignatureAlgorithmFactory.getInstance();
  }

  @Override
  public String algorithm() {
    return "ECDSA-secp256k1";
  }

  @Override
  public int publicKeyLength() {
    return 64;
  }

  @Override
  public int minSignatureLength() {
    return 65;
  }

  @Override
  public int maxSignatureLength() {
    return 65;
  }

  @Override
  public Signer newSigner() {
    final KeyPair keyPair = ecdsa().generateKeyPair();
    return new Signer() {
      @Override
      public Bytes publicKey() {
        return keyPair.getPublicKey().getEncodedBytes();
      }

      @Override
      public Bytes sign(final Bytes32 message) {
        return ecdsa().sign(message, keyPair).encodedBytes();
      }
    };
  }

  @Override
  public boolean verify(final Bytes32 message, final Bytes signature, final Bytes publicKey) {
    final SignatureAlgorithm algorithm = ecdsa();
    return algorithm.verify(
        message,
        algorithm.decodeSignature(signature),
        algorithm.createPublicKey(publicKey),
        data -> data);
  }
}
