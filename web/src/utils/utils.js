export function getBase64(file) {
  return new Promise((resolve, reject) => {
    let reader = new FileReader();
    reader.readAsDataURL(file);
    reader.onload = function () {
      resolve(reader.result.substring(reader.result.indexOf(",") + 1));
    };
    reader.onerror = function (error) {
      reject("Error: ", error);
    };
  });
}
