export function queryString(url,name) {
  console.log(url+"url")
  const params = new URLSearchParams(url);
  return params.get(name);
}
