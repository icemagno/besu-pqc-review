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

import java.util.Optional;

import org.apache.tuweni.bytes.Bytes;

/**
 * Cryptographic Artifact Adapter: encodes and decodes the post-quantum evidence carried as the
 * suffix {@code signature || publicKey || signatureLength (2 bytes)}, using the artifact sizes
 * declared by the provider.
 */
public final class PqcEvidenceCodec {

  private PqcEvidenceCodec() {}

  /** Decoded evidence. */
  public static final class Evidence {
    private final Bytes signature;
    private final Bytes publicKey;

    private Evidence(final Bytes signature, final Bytes publicKey) {
      this.signature = signature;
      this.publicKey = publicKey;
    }

    /**
     * The signature.
     *
     * @return the signature
     */
    public Bytes signature() {
      return signature;
    }

    /**
     * The public key.
     *
     * @return the public key
     */
    public Bytes publicKey() {
      return publicKey;
    }
  }

  /**
   * Encodes the evidence suffix.
   *
   * @param signature the signature
   * @param publicKey the public key
   * @return signature || publicKey || signatureLength
   */
  public static Bytes encode(final Bytes signature, final Bytes publicKey) {
    return Bytes.concatenate(signature, publicKey, Bytes.ofUnsignedShort(signature.size()));
  }

  /**
   * Decodes the evidence suffix of {@code data} for the given provider.
   *
   * @param data the bytes ending with the evidence
   * @param provider the provider declaring the artifact sizes
   * @return the evidence, or empty if absent or malformed
   */
  public static Optional<Evidence> decode(final Bytes data, final PqcSignatureProvider provider) {
    final int publicKeyLength = provider.publicKeyLength();
    if (data.size() < publicKeyLength + 2) {
      return Optional.empty();
    }
    final int signatureLength = data.slice(data.size() - 2, 2).toInt();
    if (signatureLength < provider.minSignatureLength()
        || signatureLength > provider.maxSignatureLength()
        || data.size() < signatureLength + publicKeyLength + 2) {
      return Optional.empty();
    }
    final int publicKeyOffset = data.size() - 2 - publicKeyLength;
    return Optional.of(
        new Evidence(
            data.slice(publicKeyOffset - signatureLength, signatureLength),
            data.slice(publicKeyOffset, publicKeyLength)));
  }
}
