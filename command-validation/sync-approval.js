let original = null;
let loadError = null;
import("./approval.js")
  .then((module) => (original = module.default))
  .catch((error) => (loadError = error));
function approval(command, state) {
  if (loadError) {
    throw loadError;
  }
  if (!original) {
    throw new Error("Module is not yet loaded.");
  }
  return original(command, state);
}
