# Tabela de hashes dos sete estados

| Estado | Commit | Árvore | Descrição |
|---|---|---|---|
| B0 | `0877308e21e790c3265ed1599ea122abd98d8674` | `305a44f9cce58c64b9c11cc57d0efaff63b274a2` | Besu 23.4.1 original (árvore = upstream 4563ebb) + infraestrutura |
| B1.1 | `27337746beb6f29e60e6787fc01f4c9e5600d751` | `1d179652130900cb7a83fb02f33014a390a1de30` | integração direta com ML-DSA-44 |
| B1.2 | `90cde5701f42d068c42e27eb454e80a68f8bb153` | `debb28585c4e1a220900544d6fd144c984f6a1e8` | B1 após troca ML-DSA-44 -> Falcon-512 |
| B2.1 | `604a6d3e84f073c6463bc855d6656186866bd99a` | `076170dd93de00f646a0d48a157252cd0e8bf682` | integração via AAAC com ML-DSA-44 |
| B2.2 | `f95ef34828422d35c5d9467b605a958b6a51eba4` | `dae582956e47f780416335b36af3724df2fadee6` | B2 após troca ML-DSA-44 -> Falcon-512 |
| B1.3 | `20b407d1567a4004eb038c096b35fa441112e919` | `404a5553e209acf0b23ef556f77d456cb8298aa9` | B1 após troca Falcon-512 -> SLH-DSA-SHA2-128f |
| B2.3 | `77086c79447ff830715b20d9dc08b8d5d65595c5` | `519db0da77b61da252779fe82f47c023c58d49ac` | B2 após troca Falcon-512 -> SLH-DSA-SHA2-128f |

Árvore do snapshot `upstream-23.4.1`: `6c8dbeece50357ad233c5b920564c2781b5daf0d` (idêntica à árvore do commit oficial `4563ebbcec8a32d031e862c57734c3569e0f37a6`).
