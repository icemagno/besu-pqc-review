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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import org.hyperledger.besu.crypto.Hash;

import org.apache.tuweni.bytes.Bytes;
import org.apache.tuweni.bytes.Bytes32;
import org.junit.jupiter.api.Test;

public class SlhDsaProviderTest {

  private static final Bytes32 MESSAGE = Hash.keccak256(Bytes.wrap("besu-pqc".getBytes(UTF_8)));
  private final PqcSignatureProvider provider = new SlhDsaProvider();

  @Test
  public void artifactsHaveSlhDsa128fSizes() {
    final PqcSignatureProvider.Signer signer = provider.newSigner();
    assertThat(signer.publicKey().size()).isEqualTo(provider.publicKeyLength());
    assertThat(signer.sign(MESSAGE).size())
        .isBetween(provider.minSignatureLength(), provider.maxSignatureLength());
  }

  @Test
  public void signatureVerifies() {
    final PqcSignatureProvider.Signer signer = provider.newSigner();
    assertThat(provider.verify(MESSAGE, signer.sign(MESSAGE), signer.publicKey())).isTrue();
  }

  @Test
  public void tamperedMessageIsRejected() {
    final PqcSignatureProvider.Signer signer = provider.newSigner();
    final Bytes signature = signer.sign(MESSAGE);
    final Bytes32 tampered = Hash.keccak256(Bytes.wrap("besu-pqc!".getBytes(UTF_8)));
    assertThat(provider.verify(tampered, signature, signer.publicKey())).isFalse();
  }

  @Test
  public void signatureFromOtherKeyIsRejected() {
    final Bytes signature = provider.newSigner().sign(MESSAGE);
    assertThat(provider.verify(MESSAGE, signature, provider.newSigner().publicKey())).isFalse();
  }
}
