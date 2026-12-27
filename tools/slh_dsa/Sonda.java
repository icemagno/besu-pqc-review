import org.hyperledger.besu.crypto.aaac.*;
import org.apache.tuweni.bytes.Bytes32;
public class Sonda {
  public static void main(String[] a) {
    Bytes32 m = Bytes32.random();
    for (String alg : new String[]{"ML-DSA-44","Falcon-512","SLH_DSA_PURE_SHA2_128F"}) {
      PqcProviderRegistry.activate(alg);
      PqcSignatureProvider p = PqcProviderRegistry.active().get();
      PqcSignatureProvider.Signer s = p.newSigner();
      var sig = s.sign(m);
      boolean ok = p.verify(m, sig, s.publicKey());
      var bad = sig.mutableCopy(); bad.set(10, (byte)(bad.get(10)^1));
      boolean ko = p.verify(m, bad, s.publicKey());
      System.out.println(alg+" pk="+s.publicKey().size()+" sig="+sig.size()+" valida="+ok+" adulterada="+ko);
    }
  }
}
