import { useEffect, useState } from "react";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import toast from "react-hot-toast";
import {
  Card,
  CardContent,
  Typography,
  Button,
  TextField,
  Stack,
  Chip,
  Box
} from "@mui/material";

export default function MfaSetup() {
  const [secret, setSecret] = useState(null);
  const [uri, setUri] = useState(null);
  const [code, setCode] = useState("");
  const [profile, setProfile] = useState(null);
  const [disablePwd, setDisablePwd] = useState("");
  const [disableCode, setDisableCode] = useState("");
  const [recoveryCodes, setRecoveryCodes] = useState([]);

  const reloadProfile = async () => {
    try {
      const { data } = await api.get("/api/auth/me");
      setProfile(data);
    } catch (e) {
      console.error(e);
    }
  };

  useEffect(() => {
    reloadProfile();
  }, []);

  const begin = async () => {
    try {
      const { data } = await api.post("/api/auth/mfa/setup");
      setSecret(data.secret);
      setUri(data.otpauthUri);
      toast.success("Secret MFA dibuat. Scan dengan Authenticator.");
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
    }
  };

  const verify = async (e) => {
    e.preventDefault();
    try {
      await api.post("/api/auth/mfa/verify-setup", { code });
      toast.success("MFA aktif");
      setCode("");
      setSecret(null);
      setUri(null);
      await reloadProfile();
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
    }
  };

  const disable = async (e) => {
    e.preventDefault();
    try {
      await api.post("/api/auth/mfa/disable", { password: disablePwd, code: disableCode });
      toast.success("MFA dinonaktifkan");
      setDisablePwd("");
      setDisableCode("");
      setRecoveryCodes([]);
      await reloadProfile();
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
    }
  };

  const generateRecovery = async () => {
    try {
      const { data } = await api.post("/api/auth/mfa/recovery/generate");
      setRecoveryCodes(data.codes || []);
      toast.success("Recovery codes dibuat. Simpan di tempat aman.");
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
    }
  };

  return (
    <AppShell>
      <Stack spacing={3}>
        <Card>
          <CardContent>
            <Stack direction="row" justifyContent="space-between" alignItems="center">
              <Box>
                <Typography variant="h6">Two-Step Verification (TOTP)</Typography>
                <Typography variant="body2" color="text.secondary">
                  Tambahkan lapisan keamanan ekstra pada akun Anda.
                </Typography>
              </Box>
              {profile && (
                <Chip
                  label={profile.mfaEnabled ? "MFA Aktif" : "MFA Nonaktif"}
                  color={profile.mfaEnabled ? "success" : "default"}
                  variant={profile.mfaEnabled ? "filled" : "outlined"}
                />
              )}
            </Stack>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="subtitle1" gutterBottom>
              Aktifkan MFA
            </Typography>
            {!secret && (
              <Button onClick={begin}>
                Generate Secret
              </Button>
            )}

            {secret && (
              <Stack spacing={2} sx={{ mt: 2 }}>
                <Box>
                  <Typography variant="body2" color="text.secondary">
                    Secret
                  </Typography>
                  <Box
                    component="code"
                    sx={{
                      display: "block",
                      mt: 0.5,
                      p: 1,
                      bgcolor: "rgba(15,23,42,0.9)",
                      borderRadius: 1,
                      wordBreak: "break-all"
                    }}
                  >
                    {secret}
                  </Box>
                  <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                    Tambahkan ke Google Authenticator / Microsoft Authenticator.
                    Jika aplikasi mendukung QR/URI, gunakan:
                  </Typography>
                  <Box
                    component="code"
                    sx={{
                      display: "block",
                      mt: 0.5,
                      p: 1,
                      fontSize: 12,
                      bgcolor: "rgba(15,23,42,0.9)",
                      borderRadius: 1,
                      wordBreak: "break-all"
                    }}
                  >
                    {uri}
                  </Box>
                </Box>

                <Box component="form" onSubmit={verify}>
                  <Stack direction={{ xs: "column", sm: "row" }} spacing={2} alignItems="center">
                    <TextField
                      label="OTP"
                      placeholder="123456"
                      size="small"
                      value={code}
                      onChange={(e) => setCode(e.target.value)}
                      inputProps={{ maxLength: 6 }}
                    />
                    <Button type="submit">
                      Verify OTP
                    </Button>
                  </Stack>
                </Box>
              </Stack>
            )}
          </CardContent>
        </Card>

        {profile?.mfaEnabled && (
          <Card>
            <CardContent>
              <Typography variant="subtitle1" gutterBottom>
                Recovery Codes
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                Recovery codes bisa digunakan jika Anda kehilangan akses ke aplikasi Authenticator.
              </Typography>
              <Button onClick={generateRecovery} sx={{ mb: 2 }}>
                Generate Recovery Codes
              </Button>
              {recoveryCodes.length > 0 && (
                <Box
                  sx={{
                    p: 2,
                    bgcolor: "rgba(15,23,42,0.9)",
                    borderRadius: 1,
                    mt: 1
                  }}
                >
                  <Typography variant="body2" color="warning.main" sx={{ mb: 1 }}>
                    Codes hanya ditampilkan sekali. Simpan sekarang sebelum menutup halaman.
                  </Typography>
                  <Stack spacing={0.5} sx={{ fontFamily: "monospace", fontSize: 14 }}>
                    {recoveryCodes.map((c) => (
                      <span key={c}>{c}</span>
                    ))}
                  </Stack>
                </Box>
              )}
            </CardContent>
          </Card>
        )}

        {profile?.mfaEnabled && (
          <Card>
            <CardContent>
              <Typography variant="subtitle1" color="error" gutterBottom>
                Nonaktifkan MFA
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                Untuk keamanan, nonaktifkan MFA memerlukan password + OTP aktif.
              </Typography>
              <Box component="form" onSubmit={disable}>
                <Stack spacing={2} sx={{ maxWidth: 420 }}>
                  <TextField
                    label="Password"
                    type="password"
                    size="small"
                    value={disablePwd}
                    onChange={(e) => setDisablePwd(e.target.value)}
                  />
                  <TextField
                    label="OTP"
                    placeholder="123456"
                    size="small"
                    value={disableCode}
                    onChange={(e) => setDisableCode(e.target.value)}
                    inputProps={{ maxLength: 6 }}
                  />
                  <Button type="submit" color="error" sx={{ alignSelf: "flex-start" }}>
                    Disable MFA
                  </Button>
                </Stack>
              </Box>
            </CardContent>
          </Card>
        )}
      </Stack>
    </AppShell>
  );
}
