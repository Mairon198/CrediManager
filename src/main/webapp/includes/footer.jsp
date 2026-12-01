</section>
<footer class="page-footer">© <%=java.time.Year.now().getValue()%> CrediManager. Sistema de gestión de créditos.</footer>
</main>
</div>
<script>
const menuToggle = document.getElementById('menuToggle');
if(menuToggle){menuToggle.addEventListener('click',()=>document.getElementById('sidebar').classList.toggle('show'));}
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<%=request.getContextPath()%>/assets/js/validaciones.js"></script>
</body></html>
