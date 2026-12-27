"""Check bundled PCM against a recorded inventory. Rebuild only with the original local WAV directory."""
import argparse,base64,csv,hashlib,json
from pathlib import Path

def digest(data):
    return hashlib.sha256(data).hexdigest()

def samples():
    html=Path('assets/index.html').read_text()
    def read(name):
        return json.JSONDecoder().raw_decode(html.rsplit('const '+name+'=',1)[1])[0]
    drums,strings=read('pcm'),read('stringBank')
    assert len(drums)==72 and len(strings)==7
    for i,pcm in enumerate(drums):
        family=['acoustic','electronic'][i//36]
        voice=['kick','floor-tom','rack-tom','snare','closed-hat','open-hat'][i//6%6]
        yield f'{family}-{voice}-v{i//2%3+1}-{i%2+1}',base64.b64decode(pcm,validate=True)
    for note in strings:
        yield ('pluck' if note['pluck'] else 'bow')+'-'+str(note['hz']),base64.b64decode(note['pcm'],validate=True)

def rebuild(root,assets,inventory):
    import numpy as np
    from scipy.io import wavfile
    from scipy.signal import correlate,resample_poly
    def norm(x):
        return x/(np.sqrt(np.sum(x*x))+1e-9)
    sources={}
    for p in sorted(root.glob('sound-*/*.wav')):
        sr,x=wavfile.read(p)
        sources[digest(p.read_bytes())]=norm(resample_poly(x.astype(float).mean(axis=1),32000,sr))
    if len(sources)!=17:raise ValueError('Expected the 17 original local stereo WAV files')
    with inventory.open('w',newline='') as f:
        w=csv.writer(f,lineterminator='\n')
        w.writerow(['voice','frames_32000Hz','pcm_sha256','evidence','candidate_wav_sha256','best_similarity','runner_up'])
        for label,raw in assets:
            x=norm(np.frombuffer(raw,'<i2').astype(float))
            scores=sorted([(float(np.max(np.abs(correlate(a,x,method='fft')))),key) for key,a in sources.items()],reverse=True)
            best,key=scores[0]
            other=scores[1][0]
            match=best>=.75 and best-other>=.15
            w.writerow([label,len(x),digest(raw),'candidate' if match else 'unresolved',key if match else '',round(best,5),round(other,5)])

if __name__=='__main__':
    cli=argparse.ArgumentParser()
    cli.add_argument('--rebuild-from',type=Path)
    args=cli.parse_args()
    path=Path('sample-inventory.csv')
    assets=list(samples())
    if args.rebuild_from:rebuild(args.rebuild_from,assets,path)
    with path.open() as f:rows=list(csv.DictReader(f))
    if len(rows)!=len(assets):raise ValueError('Inventory count mismatch')
    for (name,data),row in zip(assets,rows):
        if (name,len(data)//2,digest(data))!=(row['voice'],int(row['frames_32000Hz']),row['pcm_sha256']):
            raise ValueError('Unexpected PCM for '+name)
    print(len(rows),'samples verified by hash,',sum(row['evidence']=='candidate' for row in rows),'source candidates')
