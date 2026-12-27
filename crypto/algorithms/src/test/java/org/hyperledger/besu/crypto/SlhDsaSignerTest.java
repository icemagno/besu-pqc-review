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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import org.apache.tuweni.bytes.Bytes;
import org.apache.tuweni.bytes.Bytes32;
import org.junit.jupiter.api.Test;
import org.openquantumsafe.Signature;

public class SlhDsaSignerTest {

  private static final Bytes32 MESSAGE = Hash.keccak256(Bytes.wrap("besu-pqc".getBytes(UTF_8)));

  private static boolean verify(final Bytes32 message, final Bytes signature, final Bytes key) {
    return new Signature(SlhDsaSigner.ALGORITHM)
        .verify(message.toArrayUnsafe(), signature.toArrayUnsafe(), key.toArrayUnsafe());
  }

  @Test
  public void artifactsHaveSlhDsa128fSizes() {
    final SlhDsaSigner signer = new SlhDsaSigner();
    assertThat(signer.getPublicKey().size()).isEqualTo(SlhDsaSigner.PUBLIC_KEY_LENGTH);
    assertThat(signer.sign(MESSAGE).size()).isEqualTo(SlhDsaSigner.SIGNATURE_LENGTH);
  }

  @Test
  public void signatureVerifiesWithLiboqs() {
    final SlhDsaSigner signer = new SlhDsaSigner();
    assertThat(verify(MESSAGE, signer.sign(MESSAGE), signer.getPublicKey())).isTrue();
  }

  @Test
  public void tamperedMessageIsRejected() {
    final SlhDsaSigner signer = new SlhDsaSigner();
    final Bytes signature = signer.sign(MESSAGE);
    final Bytes32 tampered = Hash.keccak256(Bytes.wrap("besu-pqc!".getBytes(UTF_8)));
    assertThat(verify(tampered, signature, signer.getPublicKey())).isFalse();
  }

  @Test
  public void signatureFromOtherKeyIsRejected() {
    final Bytes signature = new SlhDsaSigner().sign(MESSAGE);
    assertThat(verify(MESSAGE, signature, new SlhDsaSigner().getPublicKey())).isFalse();
  }
}
