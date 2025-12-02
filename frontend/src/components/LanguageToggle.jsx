import { ButtonGroup, Button } from "@mui/material";
import { useUiStore } from "../store/uiStore";
import { useTranslation } from "react-i18next";

export default function LanguageToggle({ size = "small" }) {
  const { language, setLanguage } = useUiStore();
  const { t } = useTranslation();

  return (
    <ButtonGroup
      variant="outlined"
      size={size}
      sx={{ "& .MuiButton-root": { minWidth: 40, fontSize: 12 } }}
    >
      <Button
        onClick={() => setLanguage("id")}
        variant={language === "id" ? "contained" : "outlined"}
      >
        {t("language.id")}
      </Button>
      <Button
        onClick={() => setLanguage("en")}
        variant={language === "en" ? "contained" : "outlined"}
      >
        {t("language.en")}
      </Button>
    </ButtonGroup>
  );
}
