import BuildIcon from "@mui/icons-material/Build";
import SettingsIcon from "@mui/icons-material/Settings";
import LocalShippingIcon from "@mui/icons-material/LocalShipping";
import SupportAgentIcon from "@mui/icons-material/SupportAgent";
import CheckCircleIcon from "@mui/icons-material/CheckCircle";
import DirectionsCarIcon from "@mui/icons-material/DirectionsCar";
import PrecisionManufacturingIcon from "@mui/icons-material/PrecisionManufacturing";
import DiscFullIcon from "@mui/icons-material/AlbumOutlined";
import FilterAltIcon from "@mui/icons-material/FilterAlt";
import LightbulbIcon from "@mui/icons-material/Lightbulb";
import BatteryChargingFullIcon from "@mui/icons-material/BatteryChargingFull";
import OilBarrelIcon from "@mui/icons-material/OilBarrel";

export const iconMap = {
  build: BuildIcon,
  settings: SettingsIcon,
  shipping: LocalShippingIcon,
  support: SupportAgentIcon,
  check: CheckCircleIcon,
  car: DirectionsCarIcon,
  engine: PrecisionManufacturingIcon,
  brake: DiscFullIcon,
  filter: FilterAltIcon,
  light: LightbulbIcon,
  battery: BatteryChargingFullIcon,
  oil: OilBarrelIcon,
};

export const getIcon = (name) => iconMap[name] || BuildIcon;
