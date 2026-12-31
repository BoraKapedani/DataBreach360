// DataBreach360 dashboard shell.
// Live metrics and navigation are intentionally placeholders until authenticated API flows are implemented.
document.addEventListener("DOMContentLoaded", () => {
  const links = document.querySelectorAll(".nav-item");
  links.forEach((link) => {
    link.addEventListener("click", () => {
      links.forEach((item) => item.classList.remove("active"));
      link.classList.add("active");
    });
  });
});
