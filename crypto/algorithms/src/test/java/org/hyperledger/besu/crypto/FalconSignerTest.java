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

public class FalconSignerTest {

  private static final Bytes32 MESSAGE = Hash.keccak256(Bytes.wrap("besu-pqc".getBytes(UTF_8)));

  private static boolean verify(final Bytes32 message, final Bytes signature, final Bytes key) {
    return new Signature(FalconSigner.ALGORITHM)
        .verify(message.toArrayUnsafe(), signature.toArrayUnsafe(), key.toArrayUnsafe());
  }

  @Test
  public void artifactsHaveFalcon512Sizes() {
    final FalconSigner signer = new FalconSigner();
    assertThat(signer.getPublicKey().size()).isEqualTo(FalconSigner.PUBLIC_KEY_LENGTH);
    assertThat(signer.sign(MESSAGE).size()).isBetween(1, FalconSigner.MAX_SIGNATURE_LENGTH);
  }

  @Test
  public void signatureVerifiesWithLiboqs() {
    final FalconSigner signer = new FalconSigner();
    assertThat(verify(MESSAGE, signer.sign(MESSAGE), signer.getPublicKey())).isTrue();
  }

  @Test
  public void tamperedMessageIsRejected() {
    final FalconSigner signer = new FalconSigner();
    final Bytes signature = signer.sign(MESSAGE);
    final Bytes32 tampered = Hash.keccak256(Bytes.wrap("besu-pqc!".getBytes(UTF_8)));
    assertThat(verify(tampered, signature, signer.getPublicKey())).isFalse();
  }

  @Test
  public void signatureFromOtherKeyIsRejected() {
    final Bytes signature = new FalconSigner().sign(MESSAGE);
    assertThat(verify(MESSAGE, signature, new FalconSigner().getPublicKey())).isFalse();
  }
}
