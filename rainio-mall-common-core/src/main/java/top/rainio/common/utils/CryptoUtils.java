package top.rainio.common.utils;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 混合加密工具类（RSA+AES-256-GCM）
 *
 * <p>本工具类采用RSA非对称加密与AES对称加密相结合的混合加密方案，
 * 结合了RSA密钥交换的安全性和AES加密的高效性，适用于安全通信场景。</p>
 *
 * <p><strong>核心特性：</strong></p>
 * <ul>
 *   <li>采用RSA进行密钥协商，确保密钥传输安全</li>
 *   <li>使用AES-256-GCM模式进行数据加密，提供机密性和完整性保护</li>
 *   <li>支持自动生成IV（初始化向量），避免IV重用风险</li>
 *   <li>返回Base64编码结果，便于HTTP传输和JSON序列化</li>
 * </ul>
 *
 * <p><strong>使用场景：</strong></p>
 * <ul>
 *   <li>客户端与服务端之间的敏感数据传输</li>
 *   <li>配置文件加密存储</li>
 *   <li>数据库敏感字段加密</li>
 *   <li>跨系统安全通信</li>
 * </ul>
 *
 * <p><strong>安全建议：</strong></p>
 * <ul>
 *   <li>RSA私钥必须安全存储，建议使用密钥管理系统或硬件安全模块</li>
 *   <li>AES密钥为一次性使用，每次加密都应生成新密钥</li>
 *   <li>定期轮换RSA密钥对</li>
 *   <li>生产环境禁止在代码中硬编码密钥</li>
 * </ul>
 *
 * @author Rainio
 * @version 1.0.0
 * @since 2026-02-06
 */
public class CryptoUtils {

    // === RSA配置 ===

    /**
     * RSA算法标识
     */
    public static final String ALGORITHM_RSA = "RSA";

    /**
     * 数字签名算法
     */
    public static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    /**
     * RSA密钥长度
     */
    public static final int RSA_KEY_SIZE = 2048;

    /**
     * 公钥在Map中的键名
     */
    public static final String PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA3Oz6Xm/iWuaC9Vs5PSDe9M0Esf9eOW2guh13rrqzZuopNH5ZOw3thfLD9HX9NZN/piTUjEw/4KUVWS/gr3Tx3Rdr8p2CZLiZk7KUroBl/i/4qfCNC/qT8/pPpeMwB2HlAM7Iw8PeaUrIdQ5/TbiPV+3cwdkw9lIIBx1lOOtSZG0+3wBt7FGzZ1Lmxq3WBWo0ga1pzXhWovMF1l+hCx2ylAHGSyxt5hVNXDFHOG8n8l6V3m1zH9xCDjgwT09LDmeiaWEMmryjDlgGg6EVaGESgA02yDUxFTpJlMEulD4xCWGYJ6ZLNSwgQcwmbddwckkiVgU0nBwjJJWpfHgz0aQScwIDAQAB";

    /**
     * 私钥在Map中的键名
     */
    public static final String PRIVATE_KEY = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDc7Ppeb+Ja5oL1Wzk9IN70zQSx/145baC6HXeuurNm6ik0flk7De2F8sP0df01k3+mJNSMTD/gpRVZL+CvdPHdF2vynYJkuJmTspSugGX+L/ip8I0L+pPz+k+l4zAHYeUAzsjDw95pSsh1Dn9NuI9X7dzB2TD2UggHHWU461JkbT7fAG3sUbNnUubGrdYFajSBrWnNeFai8wXWX6ELHbKUAcZLLG3mFU1cMUc4byfyXpXebXMf3EIOODBPT0sOZ6JpYQyavKMOWAaDoRVoYRKADTbINTEVOkmUwS6UPjEJYZgnpks1LCBBzCZt13BySSJWBTScHCMklal8eDPRpBJzAgMBAAECggEAIA+jZ/1sXTe9rUC6Bkp/wLQDaJeAQ5egGdJj8i9gZguObkf1yBxbKjNoclDbLcwZhsbVMlpwcg1TE03fmWbrILmg7fp4wrLdgByMTOS6UyYAEXLPl/ubPsQb4fLzSeb64QqhV8j+58s1Wx4ppbb71SK3r57G5xWm2kLO/psmqlxrxKUf74NuFjH/1cnge1Jpdw7ZAEjdTRVE34F47qxVI0oV2opcyD8noODl+Roi871NoaBBFTTfOmr9BFv0I2lP2CMdVs1qWDawi4epeL5dDTsx2IJsmek82DCUKMLuQIXdHvc6Qae1FHta9zEOkvtsaSwNCWHZPeNnqfey5x9/JQKBgQDdsKlBDBpph7H8CRlmv6J2a2Af5w0aB5RI4Fl1kMP3EEVDOFa6xruWqXQvDNbr80CgtxbLEmGaNREw1Q2VcQluDbDR8i3VuG+7l5aWYewJxcBBajX7Y30tnQxm/L0ebqf4pZ7vsJ7csZHwSe813ToHthcDeqTnBRJTf1YEjQVa5QKBgQD/HggrD0rYZybXDV5cWpE4NXjTJiy2JD+Z6HruefGyFgN149ZAdFm7AQQfXth16BitLQesPmWby5Sb4GNnmbH4p2NehKYLkD5uuWoE2Tb0z7Ojlr0s+SYDvE7AZ6X+NjcRoDFlNgA+4RiFrqhSTcQJSa504uM4oYn/Eb8V3jRqdwKBgBN2wUV+xIrjaRMR0XMd/CudfdEPPi084R4M5I3X6fy1Jv+h4KuBa1LtCdBftjb9In151bx6nqslYZ8B9bFbPVK2TQIB21haWyUDSCtn6YtqG1ki9B5gO8tXcJFSO2CCoqjIEc5FmY0S4hdQxnnaNJAcwqSBjhziaxt9oJXBs+ipAoGAfnOAUPePfZwDYGy77MLnYBkA/ofZeZ6V98+Hv1SqPD81D+YSeHgzUcG7LWFxoV+de5jqSLHU41gRHQInw14nHLy7QEo3k1u31mII7sZLuySIQfmhYv1LnmZkEnJNkKeGvDHOyf/uNzyTTw+3VrQ9Cu1+j2k2fwdywv8k28375RkCgYB4Q4QhVU+mwdQH60fy6D/ALAI8WssV7toSV+QtL+zdKWpRKf/rIYQfAY7M9ygFn/rhDdg4FJdPq92fUsm8qUlHevCoK+aEWRk/fMeEBMaiD1QDocGe4U25rCq92c7LEoeQtq/yacxv0XWq88pYlLpi1nnAFkngS2pX235Sa1i6oQ==";

    // === AES配置（GCM模式，带验签，比CBC更安全）===

    /**
     * AES-GCM算法标识（GCM模式提供认证加密）
     */
    public static final String ALGORITHM_AES = "AES/GCM/NoPadding";

    /**
     * AES密钥长度
     */
    public static final int AES_KEY_SIZE = 256;

    /**
     * GCM模式IV长度（12字节为NIST推荐标准）
     */
    public static final int GCM_IV_LENGTH = 12;

    /**
     * GCM认证标签长度（128位提供强完整性校验）
     */
    public static final int GCM_TAG_LENGTH = 128;

    /**
     * Base64编码器（URL安全选项可根据需要调整）
     */
    public static final Base64.Encoder encoder = Base64.getEncoder();

    /**
     * Base64解码器
     */
    public static final Base64.Decoder decoder = Base64.getDecoder();

    /**
     * AES-GCM加密密钥（Base64编码格式，256位）
     */
    public static final String AES_KEY = "IhMZYlFgebRNZOtkf2suhttI5vdFPYFOfZ20EsSM94s=";

    /**
     * AES-GCM初始化向量IV（Base64编码格式，12字节，符合NIST推荐标准）
     */
    public static final String GCM_IV = "aJzLXqisLhC7HDlo";


    /**
     * 生成RSA密钥对
     *
     * <p>生成符合PKCS#8标准的RSA密钥对，返回Base64编码的密钥字符串。</p>
     *
     * <p><strong>密钥管理建议：</strong></p>
     * <ul>
     *   <li>公钥可公开分发，用于客户端加密</li>
     *   <li>私钥必须安全存储，建议使用密钥管理系统</li>
     *   <li>生产环境应避免将密钥硬编码在代码中</li>
     * </ul>
     *
     * @return 包含公钥和私钥的Map，键名为"publicKey"和"privateKey"
     * @throws NoSuchAlgorithmException 当RSA算法不可用时抛出
     * @example <pre>{@code
     * Map<String, String> keyPair = CryptoUtils.generateRsaKeyPair();
     * String publicKey = keyPair.get("publicKey");
     * String privateKey = keyPair.get("privateKey");
     * }</pre>
     */
    public static Map<String, String> generateRsaKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance(ALGORITHM_RSA);
        keyGen.initialize(RSA_KEY_SIZE);
        KeyPair keyPair = keyGen.generateKeyPair();
        String pubKey = encoder.encodeToString(keyPair.getPublic().getEncoded());
        String priKey = encoder.encodeToString(keyPair.getPrivate().getEncoded());
        Map<String, String> keyMap = new HashMap<>(2);
        keyMap.put(PUBLIC_KEY, pubKey);
        keyMap.put(PRIVATE_KEY, priKey);
        return keyMap;
    }

    /**
     * 生成随机AES-256密钥
     *
     * <p>生成符合AES-256标准的对称密钥，长度为32字节（256位）。</p>
     *
     * <p><strong>注意：</strong>每次加密都应使用不同的AES密钥，确保前向安全性。</p>
     *
     * @return AES-256密钥的字节数组
     * @throws NoSuchAlgorithmException 当AES算法不可用时抛出
     */
    public static byte[] generateAes256Key() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(AES_KEY_SIZE);
        return keyGen.generateKey().getEncoded();
    }

    /**
     * 生成GCM模式随机IV（初始化向量）
     *
     * <p>生成12字节的随机IV，符合NIST SP 800-38D标准。</p>
     *
     * <p><strong>安全要求：</strong></p>
     * <ul>
     *   <li>同一密钥下IV必须唯一</li>
     *   <li>IV不需要保密，但不可预测</li>
     *   <li>建议使用密码学安全的随机数生成器</li>
     * </ul>
     *
     * @return 12字节的IV数组
     */
    public static byte[] generateGcmIv() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * AES-GCM加密
     *
     * <p>使用AES-256-GCM模式对数据进行加密和认证。</p>
     *
     * <p><strong>加密流程：</strong></p>
     * <ol>
     *   <li>使用指定的AES密钥和IV初始化GCM加密器</li>
     *   <li>对明文进行加密并生成128位认证标签</li>
     *   <li>返回包含密文和认证标签的字节数组</li>
     * </ol>
     *
     * @param plainBytes 待加密的明文字节数组
     * @param aesKey     AES密钥（32字节）
     * @param iv         初始化向量（12字节）
     * @return 加密后的密文字节数组（包含认证标签）
     * @throws Exception 当加密过程中发生错误时抛出
     */
    public static byte[] aesGcmEncrypt(byte[] plainBytes, byte[] aesKey, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);
        return cipher.doFinal(plainBytes);
    }

    /**
     * AES-GCM加密（字符串重载版）
     *
     * <p>封装字节数组加密方法，适配字符串入参和出参，简化业务使用。</p>
     *
     * <p><strong>处理流程：</strong></p>
     * <ol>
     *   <li>明文按UTF-8编码为字节数组</li>
     *   <li>AES密钥、IV按Base64解码为字节数组</li>
     *   <li>调用字节数组版加密方法完成加密</li>
     *   <li>加密结果字节数组按Base64编码为字符串返回</li>
     * </ol>
     *
     * @param plainStr 待加密的明文字符串
     * @param aesKey   Base64编码的AES密钥字符串
     * @param iv       Base64编码的初始化向量字符串
     * @return Base64编码的加密结果字符串（包含密文和认证标签）
     * @throws Exception 当加密过程中发生错误时抛出
     */
    public static String aesGcmEncrypt(String plainStr, String aesKey, String iv) throws Exception {
        byte[] plainBytes = plainStr.getBytes();
        byte[] aesKeyBytes = decoder.decode(aesKey);
        byte[] ivBytes = decoder.decode(iv);
        byte[] cipherBytes = aesGcmEncrypt(plainBytes, aesKeyBytes, ivBytes);
        return encoder.encodeToString(cipherBytes);
    }

    /**
     * AES-GCM解密
     *
     * <p>使用AES-256-GCM模式对数据进行解密和认证验证。</p>
     *
     * <p><strong>注意：</strong>解密时会自动验证认证标签，确保数据完整性。</p>
     *
     * @param cipherBytes 密文字节数组（包含认证标签）
     * @param aesKey      AES密钥（32字节）
     * @param iv          初始化向量（12字节）
     * @return 解密后的明文字节数组
     * @throws Exception 当解密过程中发生错误时抛出，包含AEADBadTagException（数据被篡改）等加密相关异常
     */
    public static byte[] aesGcmDecrypt(byte[] cipherBytes, byte[] aesKey, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);
        return cipher.doFinal(cipherBytes);
    }

    /**
     * AES-GCM解密（字符串重载版）
     *
     * <p>封装字节数组解密方法，适配字符串入参和出参，简化业务使用。</p>
     *
     * <p><strong>处理流程：</strong></p>
     * <ol>
     *   <li>密文按Base64解码为字节数组</li>
     *   <li>AES密钥、IV按Base64解码为字节数组</li>
     *   <li>调用字节数组版解密方法完成解密（自动验证认证标签）</li>
     *   <li>解密结果字节数组按UTF-8编码为明文字符串返回</li>
     * </ol>
     *
     * <p><strong>注意：</strong>解密时会自动验证认证标签，数据被篡改会抛出AEADBadTagException异常。</p>
     *
     * @param cipherStr Base64编码的密文字符串（包含密文和认证标签）
     * @param aesKey    Base64编码的AES密钥字符串
     * @param iv        Base64编码的初始化向量字符串
     * @return 解密后的明文字符串
     * @throws Exception 当解密过程中发生错误时抛出，包含AEADBadTagException（数据被篡改）等加密相关异常
     */
    public static String aesGcmDecrypt(String cipherStr, String aesKey, String iv) throws Exception {
        byte[] cipherBytes = decoder.decode(cipherStr);
        byte[] aesKeyBytes = decoder.decode(aesKey);
        byte[] ivBytes = decoder.decode(iv);
        byte[] plainBytes = aesGcmDecrypt(cipherBytes, aesKeyBytes, ivBytes);
        return new String(plainBytes);
    }

    /**
     * RSA公钥加密
     *
     * <p>使用RSA公钥对数据进行加密，适用于加密小型数据（如AES密钥）。</p>
     *
     * <p><strong>注意：</strong>RSA加密有长度限制（2048位密钥最大加密245字节），
     * 主要用于加密对称密钥，而非大量数据。</p>
     *
     * @param data            待加密的字节数组
     * @param publicKeyBase64 Base64编码的RSA公钥
     * @return Base64编码的密文字符串
     * @throws Exception 当加密过程中发生错误时抛出
     */
    public static String rsaEncryptByPublicKey(byte[] data, String publicKeyBase64) throws Exception {
        byte[] pubKeyBytes = decoder.decode(publicKeyBase64.getBytes(StandardCharsets.UTF_8));
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(pubKeyBytes);
        PublicKey pubKey = KeyFactory.getInstance(ALGORITHM_RSA).generatePublic(keySpec);
        Cipher cipher = Cipher.getInstance(ALGORITHM_RSA);
        cipher.init(Cipher.ENCRYPT_MODE, pubKey);
        return encoder.encodeToString(cipher.doFinal(data));
    }

    /**
     * RSA私钥解密
     *
     * <p>使用RSA私钥对数据进行解密。</p>
     *
     * @param cipherBase64     Base64编码的密文字符串
     * @param privateKeyBase64 Base64编码的RSA私钥
     * @return 解密后的字节数组
     * @throws Exception 当解密过程中发生错误时抛出
     */
    public static byte[] rsaDecryptByPrivateKey(String cipherBase64, String privateKeyBase64) throws Exception {
        byte[] priKeyBytes = decoder.decode(privateKeyBase64.getBytes(StandardCharsets.UTF_8));
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(priKeyBytes);
        PrivateKey priKey = KeyFactory.getInstance(ALGORITHM_RSA).generatePrivate(keySpec);
        Cipher cipher = Cipher.getInstance(ALGORITHM_RSA);
        cipher.init(Cipher.DECRYPT_MODE, priKey);
        return cipher.doFinal(decoder.decode(cipherBase64.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * 混合加密核心方法
     *
     * <p><strong>加密流程：</strong></p>
     * <ol>
     *   <li>生成随机AES-256密钥和GCM-IV</li>
     *   <li>使用AES-GCM加密明文数据</li>
     *   <li>使用RSA公钥加密AES密钥</li>
     *   <li>将所有结果Base64编码后返回</li>
     * </ol>
     *
     * <p><strong>返回数据结构：</strong></p>
     * <pre>
     * {
     *   "rsaAesKey": "RSA加密后的AES密钥(Base64)",
     *   "aesCipher": "AES加密后的业务密文(Base64)",
     *   "gcmIv": "GCM初始化向量(Base64)"
     * }
     * </pre>
     *
     * @param plainText          待加密的明文字符串
     * @param rsaPublicKeyBase64 接收方的RSA公钥（Base64编码）
     * @return 包含加密结果的Map，可直接用于网络传输
     * @throws Exception 当加密过程中发生错误时抛出
     * @example <pre>{@code
     * // 客户端加密
     * String plainText = "敏感业务数据";
     * String serverPublicKey = "MIIBIjANBgkqhki..."; // 服务端公钥
     * Map<String, String> encryptedData = CryptoUtils.hybridEncrypt(plainText, serverPublicKey);
     *
     * // 将encryptedData通过HTTP/JSON发送给服务端
     * }</pre>
     */
    public static Map<String, String> hybridEncrypt(String plainText, String rsaPublicKeyBase64) throws Exception {
        // 1. 生成一次性AES密钥和GCM-IV
        byte[] aesKey = generateAes256Key();
        byte[] gcmIv = generateGcmIv();
        // 2. AES加密明文
        byte[] aesCipherBytes = aesGcmEncrypt(plainText.getBytes(StandardCharsets.UTF_8), aesKey, gcmIv);
        // 3. RSA加密AES密钥
        String rsaEncryptAesKey = rsaEncryptByPublicKey(aesKey, rsaPublicKeyBase64);
        // 4. 所有字节数组转Base64，方便HTTP传输（接口参数/JSON）
        Map<String, String> encryptResult = new HashMap<>(3);
        encryptResult.put("rsaAesKey", rsaEncryptAesKey); // RSA加密后的AES密钥
        encryptResult.put("aesCipher", encoder.encodeToString(aesCipherBytes)); // AES加密后的业务密文
        encryptResult.put("gcmIv", encoder.encodeToString(gcmIv)); // GCM-IV（解密需要）
        return encryptResult;
    }

    /**
     * 混合解密核心方法
     *
     * <p><strong>解密流程：</strong></p>
     * <ol>
     *   <li>解析加密数据Map中的各个字段</li>
     *   <li>使用RSA私钥解密AES密钥</li>
     *   <li>使用AES-GCM解密业务数据</li>
     *   <li>返回解密后的明文字符串</li>
     * </ol>
     *
     * @param encryptResult       加密结果Map，包含rsaAesKey、aesCipher和gcmIv三个字段
     * @param rsaPrivateKeyBase64 接收方的RSA私钥（Base64编码）
     * @return 解密后的明文字符串
     * @throws Exception 当解密过程中发生错误时抛出，包含参数不完整、数据完整性校验失败、加密相关异常等
     * @example <pre>{@code
     * // 服务端解密
     * Map<String, String> receivedData = ...; // 从客户端接收的数据
     * String serverPrivateKey = "MIIEvQIBADANBgkqhki..."; // 服务端私钥
     * String plainText = CryptoUtils.hybridDecrypt(receivedData, serverPrivateKey);
     * }</pre>
     */
    public static String hybridDecrypt(Map<String, String> encryptResult, String rsaPrivateKeyBase64) throws Exception {
        // 1. 解析入参，Base64转字节数组
        String rsaAesKey = encryptResult.get("rsaAesKey");
        String aesCipher = encryptResult.get("aesCipher");
        String gcmIv = encryptResult.get("gcmIv");
        byte[] aesKey = rsaDecryptByPrivateKey(rsaAesKey, rsaPrivateKeyBase64);
        byte[] cipherBytes = decoder.decode(aesCipher.getBytes(StandardCharsets.UTF_8));
        byte[] ivBytes = decoder.decode(gcmIv.getBytes(StandardCharsets.UTF_8));
        // 2. AES解密得到明文
        byte[] plainBytes = aesGcmDecrypt(cipherBytes, aesKey, ivBytes);
        return new String(plainBytes, StandardCharsets.UTF_8);
    }

    /**
     * 测试方法
     *
     * <p><strong>注意：</strong>生产环境应删除此方法，仅用于开发测试。</p>
     *
     * @param args 命令行参数（未使用）
     * @throws Exception 测试过程中可能抛出的异常
     */
    public static void main(String[] args) throws Exception {
        String s = aesGcmEncrypt("1234", AES_KEY, GCM_IV);
        String s1 = aesGcmDecrypt(s, AES_KEY, GCM_IV);
        System.out.println(s);
        System.out.println(s1);
    }
}