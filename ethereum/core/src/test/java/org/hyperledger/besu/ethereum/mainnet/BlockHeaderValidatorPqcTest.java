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
package org.hyperledger.besu.ethereum.mainnet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.hyperledger.besu.crypto.aaac.PqcEvidenceCodec;
import org.hyperledger.besu.crypto.aaac.PqcProviderRegistry;
import org.hyperledger.besu.crypto.aaac.PqcSignatureProvider;
import org.hyperledger.besu.datatypes.Hash;
import org.hyperledger.besu.ethereum.ProtocolContext;
import org.hyperledger.besu.ethereum.core.BlockHeader;
import org.hyperledger.besu.ethereum.core.BlockHeaderTestFixture;

import org.apache.tuweni.bytes.Bytes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BlockHeaderValidatorPqcTest {

  private final ProtocolContext protocolContext = mock(ProtocolContext.class);
  private final BlockHeaderValidator validator = new BlockHeaderValidator.Builder().build();

  @BeforeEach
  public void enablePqc() {
    PqcProviderRegistry.activate("ML-DSA-44");
  }

  @AfterEach
  public void disablePqc() {
    PqcProviderRegistry.deactivate();
  }

  private static PqcSignatureProvider.Signer newSigner() {
    return PqcProviderRegistry.active().orElseThrow().newSigner();
  }

  private static BlockHeaderTestFixture fixture() {
    return new BlockHeaderTestFixture()
        .number(42)
        .parentHash(Hash.hash(Bytes.of(1)))
        .extraData(Bytes.of(0xbe, 0x50));
  }

  private static BlockHeader headerWithEvidence(
      final PqcSignatureProvider.Signer signer, final Bytes signature) {
    final Bytes evidence = PqcEvidenceCodec.encode(signature, signer.publicKey());
    return fixture().extraData(Bytes.concatenate(Bytes.of(0xbe, 0x50), evidence)).buildHeader();
  }

  private boolean validate(final BlockHeader header) {
    return validator.validateHeader(header, header, protocolContext, HeaderValidationMode.FULL);
  }

  @Test
  public void headerWithValidEvidenceIsAccepted() {
    final PqcSignatureProvider.Signer signer = newSigner();
    final Bytes signature =
        signer.sign(BlockHeaderValidator.pqcEvidenceMessage(fixture().buildHeader()));
    assertThat(validate(headerWithEvidence(signer, signature))).isTrue();
  }

  @Test
  public void evidenceForAnotherBlockIsRejected() {
    final PqcSignatureProvider.Signer signer = newSigner();
    final Bytes signature =
        signer.sign(BlockHeaderValidator.pqcEvidenceMessage(fixture().number(43).buildHeader()));
    assertThat(validate(headerWithEvidence(signer, signature))).isFalse();
  }

  @Test
  public void headerWithoutEvidenceIsRejected() {
    assertThat(validate(fixture().buildHeader())).isFalse();
  }

  @Test
  public void headerWithoutEvidenceIsAcceptedWhenPqcDisabled() {
    PqcProviderRegistry.deactivate();
    assertThat(validate(fixture().buildHeader())).isTrue();
  }
}
