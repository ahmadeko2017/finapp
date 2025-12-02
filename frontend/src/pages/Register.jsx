import { useForm } from "react-hook-form";
import { yupResolver } from "@hookform/resolvers/yup";
import * as yup from "yup";
import api from "../api/client";
import { useNavigate, Link as RouterLink } from "react-router-dom";
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Stack,
  Link
} from "@mui/material";
import toast from "react-hot-toast";
import LanguageToggle from "../components/LanguageToggle";
import { useTranslation } from "react-i18next";

const schema = yup.object({
  name: yup.string().required(),
  email: yup.string().email().required(),
  password: yup.string().min(6).required()
});

export default function Register() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting }
  } = useForm({ resolver: yupResolver(schema) });

  const onSubmit = async (values) => {
    try {
      await api.post("/api/auth/register", values);
      toast.success("Register success");
      navigate("/login");
    } catch (err) {
      toast.error(err.response?.data?.message || err.message);
    }
  };

  return (
    <Box
      sx={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        bgcolor: "background.default",
        position: "relative"
      }}
    >
      <Box sx={{ position: "absolute", top: 16, right: 16 }}>
        <LanguageToggle size="small" />
      </Box>

      <Card sx={{ maxWidth: 480, width: "100%" }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            {t("auth.registerTitle")}
          </Typography>
          <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
            <Stack spacing={2}>
              <TextField
                label={t("auth.name")}
                fullWidth
                size="small"
                {...register("name")}
                error={!!errors.name}
                helperText={errors.name?.message}
              />
              <TextField
                label={t("auth.email")}
                fullWidth
                size="small"
                {...register("email")}
                error={!!errors.email}
                helperText={errors.email?.message}
              />
              <TextField
                label={t("auth.password")}
                type="password"
                fullWidth
                size="small"
                {...register("password")}
                error={!!errors.password}
                helperText={errors.password?.message}
              />
              <Button
                type="submit"
                variant="contained"
                disabled={isSubmitting}
              >
                {t("auth.registerButton")}
              </Button>

              <Typography variant="body2" color="text.secondary">
                {t("auth.loginTitle")}{" "}
                <Link component={RouterLink} to="/login">
                  {t("auth.loginButton")}
                </Link>
              </Typography>
            </Stack>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}
