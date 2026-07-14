param(
    [string]$CertDir = "$PSScriptRoot\..\certs",
    [string[]]$DnsNames = @("localhost"),
    [string[]]$IpAddresses = @("127.0.0.1", "10.0.2.2")
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Join-Bytes {
    param([byte[][]]$Arrays)

    $list = New-Object System.Collections.Generic.List[byte]

    foreach ($array in $Arrays) {
        if ($null -ne $array) {
            $list.AddRange([byte[]]$array)
        }
    }

    return $list.ToArray()
}

function Encode-Length {
    param([int]$Length)

    if ($Length -lt 128) {
        return [byte[]]@([byte]$Length)
    }

    $bytes = New-Object System.Collections.Generic.List[byte]
    $value = $Length

    while ($value -gt 0) {
        $bytes.Insert(0, [byte]($value -band 0xff))
        $value = $value -shr 8
    }

    return Join-Bytes @(
        [byte[]]@([byte](0x80 -bor $bytes.Count)),
        $bytes.ToArray()
    )
}

function Encode-Integer {
    param([byte[]]$Value)

    if ($null -eq $Value -or $Value.Length -eq 0) {
        $Value = [byte[]]@(0)
    }

    $start = 0

    while (($Value.Length - $start) -gt 1 -and $Value[$start] -eq 0) {
        $start += 1
    }

    $clean = [byte[]]($Value[$start..($Value.Length - 1)])

    if (($clean[0] -band 0x80) -ne 0) {
        $clean = Join-Bytes @([byte[]]@(0), $clean)
    }

    return Join-Bytes @(
        [byte[]]@(0x02),
        (Encode-Length $clean.Length),
        $clean
    )
}

function Encode-Sequence {
    param([byte[]]$Content)

    return Join-Bytes @(
        [byte[]]@(0x30),
        (Encode-Length $Content.Length),
        $Content
    )
}

function ConvertTo-Pem {
    param(
        [string]$Label,
        [byte[]]$Bytes
    )

    $base64 = [Convert]::ToBase64String($Bytes)
    $lines = New-Object System.Collections.Generic.List[string]

    for ($i = 0; $i -lt $base64.Length; $i += 64) {
        $length = [Math]::Min(64, $base64.Length - $i)
        $lines.Add($base64.Substring($i, $length))
    }

    return "-----BEGIN $Label-----`n$($lines -join "`n")`n-----END $Label-----`n"
}

function Export-RsaPrivateKeyPem {
    param([System.Security.Cryptography.RSAParameters]$Parameters)

    $content = Join-Bytes @(
        (Encode-Integer ([byte[]]@(0))),
        (Encode-Integer $Parameters.Modulus),
        (Encode-Integer $Parameters.Exponent),
        (Encode-Integer $Parameters.D),
        (Encode-Integer $Parameters.P),
        (Encode-Integer $Parameters.Q),
        (Encode-Integer $Parameters.DP),
        (Encode-Integer $Parameters.DQ),
        (Encode-Integer $Parameters.InverseQ)
    )

    return ConvertTo-Pem "RSA PRIVATE KEY" (Encode-Sequence $content)
}

New-Item -ItemType Directory -Force -Path $CertDir | Out-Null

$certPath = Join-Path $CertDir "cert.pem"
$keyPath = Join-Path $CertDir "key.pem"

$rsa = [System.Security.Cryptography.RSA]::Create(2048)
$subject = New-Object System.Security.Cryptography.X509Certificates.X500DistinguishedName("CN=localhost")
$request = [System.Security.Cryptography.X509Certificates.CertificateRequest]::new(
    $subject,
    $rsa,
    [System.Security.Cryptography.HashAlgorithmName]::SHA256,
    [System.Security.Cryptography.RSASignaturePadding]::Pkcs1
)

$san = New-Object System.Security.Cryptography.X509Certificates.SubjectAlternativeNameBuilder

foreach ($dnsName in $DnsNames) {
    if (-not [string]::IsNullOrWhiteSpace($dnsName)) {
        $san.AddDnsName($dnsName)
    }
}

foreach ($ipAddress in $IpAddresses) {
    if (-not [string]::IsNullOrWhiteSpace($ipAddress)) {
        $san.AddIpAddress([System.Net.IPAddress]::Parse($ipAddress))
    }
}

$request.CertificateExtensions.Add($san.Build())
$request.CertificateExtensions.Add(
    [System.Security.Cryptography.X509Certificates.X509BasicConstraintsExtension]::new($false, $false, 0, $true)
)
$request.CertificateExtensions.Add(
    [System.Security.Cryptography.X509Certificates.X509KeyUsageExtension]::new(
        [System.Security.Cryptography.X509Certificates.X509KeyUsageFlags]::DigitalSignature -bor
            [System.Security.Cryptography.X509Certificates.X509KeyUsageFlags]::KeyEncipherment,
        $true
    )
)

$serverAuth = New-Object System.Security.Cryptography.OidCollection
$serverAuth.Add([System.Security.Cryptography.Oid]::new("1.3.6.1.5.5.7.3.1")) | Out-Null
$request.CertificateExtensions.Add(
    [System.Security.Cryptography.X509Certificates.X509EnhancedKeyUsageExtension]::new($serverAuth, $false)
)

$cert = $request.CreateSelfSigned(
    [DateTimeOffset]::UtcNow.AddDays(-1),
    [DateTimeOffset]::UtcNow.AddYears(2)
)

$certPem = ConvertTo-Pem "CERTIFICATE" $cert.Export([System.Security.Cryptography.X509Certificates.X509ContentType]::Cert)
$keyPem = Export-RsaPrivateKeyPem $rsa.ExportParameters($true)

[System.IO.File]::WriteAllText($certPath, $certPem, [System.Text.Encoding]::ASCII)
[System.IO.File]::WriteAllText($keyPath, $keyPem, [System.Text.Encoding]::ASCII)

Write-Output "TLS certificate written to $certPath"
Write-Output "TLS private key written to $keyPath"
Write-Output "DNS names: $($DnsNames -join ', ')"
Write-Output "IP addresses: $($IpAddresses -join ', ')"
