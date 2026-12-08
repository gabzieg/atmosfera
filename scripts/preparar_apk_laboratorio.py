"""Prepara overlay/init Gradle do APK local de laboratório; não altera a release.

python scripts/preparar_apk_laboratorio.py --saida CAMINHO --revisao HASH
Depois use os argumentos do Gradle mostrados ao final, a partir de android-app.
"""
import argparse
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET
import hashlib
import shutil
import subprocess
import zipfile
from concurrent.futures import ThreadPoolExecutor

ROOT = Path(__file__).resolve().parents[1]
ANDROID = 'http://schemas.android.com/apk/res/android'
TOOLS = 'http://schemas.android.com/tools'
ET.register_namespace('android', ANDROID)
ET.register_namespace('tools', TOOLS)


def embutir_acervo(overlay: Path, cache: Path):
    manifesto = json.loads((ROOT / 'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    pacotes = []
    for cena, dados in manifesto['cenas'].items():
        pacotes.append((f'pack/{cena}/_cena', dados['cena']))
        pacotes.extend((f'pack/{cena}/{arte}', a['pack']) for arte, a in dados['artes'].items())
    cache.mkdir(parents=True, exist_ok=True)
    assets = overlay / 'assets/terra_laboratorio'
    (assets / 'packs').mkdir(parents=True, exist_ok=True)

    def obter(item):
        destino, info = item
        sha = info['sha256']
        if not re.fullmatch(r'[a-f0-9]{64}', sha) or not re.fullmatch(r'pack/[a-z0-9_]+/[a-z0-9_]+\.[a-f0-9]{64}\.zip', info['arquivo']):
            raise ValueError('Pacote inválido no manifesto')
        arquivo = cache / f'{sha}.zip'
        def valido():
            return arquivo.is_file() and arquivo.stat().st_size == info['bytes'] and hashlib.sha256(arquivo.read_bytes()).hexdigest() == sha
        if not valido():
            for tentativa in range(3):
                try:
                    temporario = arquivo.with_suffix('.download')
                    subprocess.run(['curl.exe', '--fail', '--silent', '--show-error', '--max-time', '90',
                                    '--output', str(temporario),
                                    'https://pub-722473b758b144279fc34ecb931a6045.r2.dev/' + info['arquivo']], check=True)
                    dados = temporario.read_bytes()
                    if len(dados) != info['bytes'] or hashlib.sha256(dados).hexdigest() != sha:
                        raise ValueError('Tamanho/hash divergente: ' + destino)
                    arquivo.write_bytes(dados)
                    temporario.unlink()
                    break
                except Exception:
                    if tentativa == 2:
                        raise
        with zipfile.ZipFile(arquivo) as z:
            entradas = z.infolist()
            nomes = [e.filename for e in entradas if not e.is_dir()]
            if not nomes or any(not re.fullmatch(r'[a-zA-Z0-9_.-]+', n) or '..' in n for n in nomes):
                raise ValueError('Estrutura de ZIP inválida: ' + destino)
            if sum(e.file_size for e in entradas) > 256 * 1024 * 1024 or z.testzip() is not None:
                raise ValueError('ZIP inválido: ' + destino)
            expandido = sum(e.file_size for e in entradas)
        shutil.copyfile(arquivo, assets / 'packs' / arquivo.name)
        return {'destino': destino, 'sha256': sha, 'bytes': info['bytes'], 'arquivos': nomes, 'expandido': expandido}

    with ThreadPoolExecutor(max_workers=6) as pool:
        seed = list(pool.map(obter, pacotes))
    (assets / 'seed.json').write_text(json.dumps(seed, ensure_ascii=True), encoding='utf-8')
    return {'pacotes': len(seed), 'bytes_zip': sum(p['bytes'] for p in seed),
            'bytes_instalados': sum(p['expandido'] for p in seed)}


def preparar(saida: Path, revisao: str, offline: bool = False):
    if not re.fullmatch(r'[a-zA-Z0-9_-]{1,64}', revisao):
        raise ValueError('Revisão inválida')
    saida = saida.resolve()
    overlay = saida / 'overlay'
    java = overlay / 'src/com/terra/wallpaper/debug'
    res = overlay / 'res/values'
    java.mkdir(parents=True, exist_ok=True)
    res.mkdir(parents=True, exist_ok=True)
    manifest = ET.parse(ROOT / 'android-app/app/src/debug/AndroidManifest.xml')
    app = manifest.getroot().find('application')
    for alias in list(app.findall('activity-alias')):
        app.remove(alias)
    main = ET.SubElement(app, 'activity', {f'{{{ANDROID}}}name': '.ui.MainActivity'})
    ET.SubElement(main, 'intent-filter', {f'{{{TOOLS}}}node': 'removeAll'})
    lab = ET.SubElement(app, 'activity', {
        f'{{{ANDROID}}}name': '.debug.LaboratorioLauncher',
        f'{{{ANDROID}}}exported': 'true', f'{{{ANDROID}}}noHistory': 'true',
        f'{{{ANDROID}}}label': '@string/app_name'})
    intent = ET.SubElement(lab, 'intent-filter')
    ET.SubElement(intent, 'action', {f'{{{ANDROID}}}name': 'android.intent.action.MAIN'})
    ET.SubElement(intent, 'category', {f'{{{ANDROID}}}name': 'android.intent.category.LAUNCHER'})
    manifest.write(overlay / 'AndroidManifest.xml', encoding='utf-8', xml_declaration=True)
    (res / 'strings.xml').write_text('''<?xml version="1.0" encoding="utf-8"?>
<resources><string name="app_name">TERRA Laboratório</string>
<string name="wallpaper_label">TERRA Laboratório – Wallpaper</string></resources>
''', encoding='utf-8')
    # Somente o build de laboratório inclui esta entrada e seus defaults de simulação.
    (java / 'LaboratorioLauncher.java').write_text('''package com.terra.wallpaper.debug;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.terra.wallpaper.BuildConfig;
import com.terra.wallpaper.weather.WeatherCondition;
public final class LaboratorioLauncher extends Activity {
  @Override public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (!BuildConfig.DEBUG) { finish(); return; }
    SharedPreferences p = getSharedPreferences("terra_laboratorio_inicio", MODE_PRIVATE);
    if (!p.getBoolean("feito", false)) {
      DebugOverride.INSTANCE.setPremiumTeste(this, true);
      DebugOverride.INSTANCE.setDestravarPagos(this, true);
      DebugOverride.INSTANCE.setAtivo(this, false);
      DebugOverride.INSTANCE.setCondicao(this, WeatherCondition.SUNNY);
      DebugOverride.INSTANCE.setTemp(this, 20f);
      DebugOverride.INSTANCE.setVento(this, 0f);
      DebugOverride.INSTANCE.setHora(this, 12f);
      p.edit().putBoolean("feito", true).apply();
    }
    prepararAcervo();
  }
  private void prepararAcervo() {
    android.widget.TextView aviso = new android.widget.TextView(this);
    aviso.setText("Preparando o catálogo offline…");
    aviso.setGravity(android.view.Gravity.CENTER);
    setContentView(aviso);
    new Thread(() -> {
      try {
        AcervoLaboratorio.preparar(getApplicationContext(), (feito, total) -> runOnUiThread(() -> {
          if (!isDestroyed()) aviso.setText("Preparando artes: " + feito + " / " + total);
        }));
        runOnUiThread(() -> {
          if (!isDestroyed()) { startActivity(new Intent(this, DebugActivity.class)); finish(); }
        });
      } catch (Exception e) {
        runOnUiThread(() -> {
          if (!isDestroyed()) {
            aviso.setText("Não foi possível preparar o catálogo. Confira o espaço livre e toque aqui para tentar novamente.");
            aviso.setOnClickListener(v -> prepararAcervo());
          }
        });
      }
    }, "terra-catalogo-offline").start();
  }
}
'''.replace('    prepararAcervo();', '    prepararAcervo();' if offline else
            '    startActivity(new Intent(this, DebugActivity.class)); finish();'), encoding='utf-8')
    (saida / 'laboratorio.init.gradle').write_text('''// Receita local: pacote separado, sem alterar a configuração da release.
gradle.beforeProject { project ->
    if (project.path == ':app') {
        def destino = new File(gradle.startParameter.projectProperties['terraLaboratorioDir'])
        project.layout.buildDirectory.set(new File(destino, 'build/app'))
        project.pluginManager.withPlugin('com.android.application') {
            def android = project.extensions.getByName('android')
            android.buildTypes.named('debug') {
                applicationIdSuffix '.laboratorio'
                versionNameSuffix '-laboratorio-REVISAO'
            }
            android.sourceSets.getByName('debug').java.srcDir(new File(destino, 'overlay/src'))
            android.sourceSets.getByName('debug').res.srcDir(new File(destino, 'overlay/res'))
            android.sourceSets.getByName('debug').assets.srcDir(new File(destino, 'overlay/assets'))
            android.sourceSets.getByName('debug').manifest.srcFile(new File(destino, 'overlay/AndroidManifest.xml'))
        }
    }
}
'''.replace('REVISAO', revisao), encoding='utf-8')
    inventario = embutir_acervo(overlay, saida.parent / 'terra-laboratorio-acervo-cache') if offline else None
    (saida / 'receita.json').write_text(json.dumps({
        'pacote': 'com.terra.wallpaper.laboratorio', 'revisao': revisao,
        'entrada': 'com.terra.wallpaper.debug.LaboratorioLauncher',
        'fonte': str(ROOT), 'conteudo': 'catalogo completo offline' if offline else 'HD sob demanda',
        'acervo_offline': inventario,
        'premium': 'simulacao local ligada inicialmente; reversivel no painel',
        'release_alterada': False}, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({'init': str(saida / 'laboratorio.init.gradle'),
                      'propriedade': '-PterraLaboratorioDir=' + str(saida)}, ensure_ascii=True))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--saida', type=Path, required=True)
    parser.add_argument('--revisao', required=True)
    parser.add_argument('--offline', action='store_true')
    args = parser.parse_args()
    preparar(args.saida, args.revisao, args.offline)
