package br.com.marciano.fotovideo;
import android.app.*; import android.content.*; import android.database.Cursor; import android.graphics.*; import android.media.*;
import android.net.Uri; import android.os.*; import android.provider.*; import android.text.*; import android.view.*; import android.widget.*;
import java.io.*; import java.nio.ByteBuffer; import java.text.SimpleDateFormat; import java.util.*;

public class MainActivity extends Activity {
 static final int REQ_FOTO=1, REQ_MUSICA=2, W=720, H=1280, FPS=5;
 Uri fotoUri, musicaUri, videoUri; String fotoNome="", musicaNome="";
 TextView status, progressoTexto; EditText textoRodape; ProgressBar barra;
 Button btnFoto,btnMusica,btnCriar,btnCompartilhar; volatile boolean criando=false; int ultimoAnuncio=-1;
 Handler handler=new Handler(Looper.getMainLooper());

 protected void onCreate(Bundle b){super.onCreate(b);
  ScrollView scroll=new ScrollView(this); LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(20),dp(20),dp(20),dp(20));
  scroll.addView(root);
  TextView titulo=new TextView(this); titulo.setText("Foto Vídeo Acessível"); titulo.setTextSize(28);
  titulo.setTypeface(Typeface.DEFAULT_BOLD); root.addView(titulo);
  TextView ajuda=new TextView(this); ajuda.setText("Escolha uma foto e uma música completa. Se quiser, escreva um texto para aparecer centralizado no rodapé do vídeo.");
  ajuda.setTextSize(18); root.addView(ajuda);
  btnFoto=botao("Escolher foto"); root.addView(btnFoto);
  btnMusica=botao("Escolher música"); root.addView(btnMusica);
  TextView rotulo=new TextView(this); rotulo.setText("Texto no rodapé, opcional"); rotulo.setTextSize(18); root.addView(rotulo);
  textoRodape=new EditText(this); textoRodape.setHint("Escreva o texto do rodapé, se quiser");
  textoRodape.setContentDescription("Texto no rodapé, opcional"); textoRodape.setTextSize(20); textoRodape.setMinLines(2);
  root.addView(textoRodape);
  LinearLayout linha=new LinearLayout(this); linha.setOrientation(LinearLayout.HORIZONTAL);
  btnCriar=botao("Criar vídeo"); btnCompartilhar=botao("Compartilhar vídeo");
  LinearLayout.LayoutParams metade=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
  linha.addView(btnCriar,metade); linha.addView(btnCompartilhar,metade); root.addView(linha);
  btnCompartilhar.setEnabled(false);
  barra=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  barra.setMax(100); barra.setProgress(0); barra.setContentDescription("Barra de progresso da criação do vídeo");
  root.addView(barra);
  progressoTexto=new TextView(this); progressoTexto.setText("Progresso: 0 por cento"); progressoTexto.setTextSize(20);
  progressoTexto.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE); root.addView(progressoTexto);
  status=new TextView(this); status.setText("Escolha a foto e a música para começar."); status.setTextSize(18);
  status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE); root.addView(status);
  Button sobre=botao("Sobre o criador"); root.addView(sobre);
  btnFoto.setOnClickListener(v->escolher("image/*",REQ_FOTO));
  btnMusica.setOnClickListener(v->escolher("audio/*",REQ_MUSICA));
  btnCriar.setOnClickListener(v->criar());
  btnCompartilhar.setOnClickListener(v->compartilhar());
  sobre.setOnClickListener(v->sobre());
  setContentView(scroll);
 }
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
 Button botao(String t){Button b=new Button(this);b.setText(t);b.setContentDescription(t);b.setTextSize(20);b.setMinHeight(dp(64));return b;}
 void escolher(String tipo,int req){try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(tipo);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,req);}catch(Exception e){avisar("Não consegui abrir a escolha de arquivo.");}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(res!=RESULT_OK||data==null||data.getData()==null)return; Uri u=data.getData();
  try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
  String nome=nomeArquivo(u);
  if(req==REQ_FOTO){fotoUri=u;fotoNome=nome;btnFoto.setText("Foto escolhida: "+nome);btnFoto.setContentDescription("Foto escolhida: "+nome+". Toque para trocar.");avisar("Foto escolhida: "+nome);}
  else if(req==REQ_MUSICA){musicaUri=u;musicaNome=nome;btnMusica.setText("Música escolhida: "+nome);btnMusica.setContentDescription("Música escolhida: "+nome+". Toque para trocar.");avisar("Música escolhida: "+nome);}
 }
 String nomeArquivo(Uri u){Cursor c=null;try{c=getContentResolver().query(u,null,null,null,null);if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)return c.getString(i);}}catch(Exception ignored){}finally{if(c!=null)c.close();}String s=u.getLastPathSegment();return s==null?"arquivo":s;}
 void avisar(String msg){handler.post(()->{status.setText(msg);status.announceForAccessibility(msg);});}
 void progresso(int pct){pct=Math.max(0,Math.min(100,pct));final int p=pct;handler.post(()->{
   barra.setProgress(p);progressoTexto.setText("Progresso: "+p+" por cento");
   barra.setContentDescription("Progresso da criação do vídeo: "+p+" por cento");
   if(p%5==0&&p!=ultimoAnuncio){ultimoAnuncio=p;progressoTexto.announceForAccessibility(p+" por cento");}
 });}
 void criar(){
  if(criando){avisar("O vídeo já está sendo criado. Aguarde.");return;}
  if(fotoUri==null){avisar("Escolha uma foto primeiro.");btnFoto.requestFocus();return;}
  if(musicaUri==null){avisar("Escolha uma música primeiro.");btnMusica.requestFocus();return;}
  criando=true;ultimoAnuncio=-1;videoUri=null;btnCompartilhar.setEnabled(false);
  btnCriar.setEnabled(false);btnFoto.setEnabled(false);btnMusica.setEnabled(false);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  progresso(0);avisar("Criando vídeo. Aguarde.");
  final String texto=textoRodape.getText().toString().trim();
  new Thread(()->{
   try{Uri u=gerarVideo(texto);videoUri=u;progresso(100);
    handler.post(()->{somSucesso();avisar("Vídeo criado com sucesso. O botão Compartilhar vídeo está ao lado do botão Criar vídeo.");btnCompartilhar.setEnabled(true);btnCompartilhar.requestFocus();});
   }catch(Exception e){String m=mensagemErro(e);handler.post(()->avisar("Não consegui criar o vídeo. "+m));}
   finally{criando=false;handler.post(()->{btnCriar.setEnabled(true);btnFoto.setEnabled(true);btnMusica.setEnabled(true);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);});}
  }).start();
 }
 String mensagemErro(Exception e){String m=e.getMessage();if(m==null||m.trim().isEmpty())return "Tente outra foto ou outra música.";return m;}
 void somSucesso(){try{ToneGenerator t=new ToneGenerator(AudioManager.STREAM_NOTIFICATION,100);t.startTone(ToneGenerator.TONE_PROP_ACK,700);handler.postDelayed(t::release,900);}catch(Exception ignored){}
  try{Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null)v.vibrate(250);}catch(Exception ignored){}}
 void compartilhar(){if(videoUri==null){avisar("Crie o vídeo primeiro.");return;}
  try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("video/mp4");i.putExtra(Intent.EXTRA_STREAM,videoUri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartilhar vídeo"));}
  catch(Exception e){avisar("Não consegui abrir o compartilhamento.");}}
 void sobre(){new AlertDialog.Builder(this).setTitle("Sobre o criador")
  .setMessage("Marciano dos Santos, natural de Maceió, Alagoas. Pessoa com deficiência visual, pai de Evelyn, Lucas e Eloá. Formado em Análise de Sistemas e em Serviço Social, pós-graduado em Docência da Educação e especialista em acessibilidade.")
  .setPositiveButton("WhatsApp do criador",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/5582996550478")));}catch(Exception e){avisar("Não consegui abrir o WhatsApp.");}})
  .setNegativeButton("Fechar",null).show();}

 // ---------- geração ----------
 static class Amostra{byte[] dados;long pts;int flags;boolean video;Amostra(byte[] d,long p,int f,boolean v){dados=d;pts=p;flags=f;video=v;}}
 static class Trilha{MediaFormat formato;List<Amostra> amostras=new ArrayList<>();long duracaoUs=0;}

 Uri gerarVideo(String texto)throws Exception{
  Bitmap quadro=montarQuadro(texto); progresso(5);
  Trilha audio=transcodificarAudio(); progresso(60);
  long durUs=audio.duracaoUs; if(durUs<=0)throw new Exception("A música parece vazia ou não foi reconhecida.");
  Trilha video=codificarVideo(quadro,durUs); progresso(95);
  File tmp=new File(getCacheDir(),"video-temp.mp4"); if(tmp.exists())tmp.delete();
  juntar(tmp,video,audio); progresso(98);
  Uri salvo=salvar(tmp); try{tmp.delete();}catch(Exception ignored){}
  return salvo;
 }
 Bitmap montarQuadro(String texto)throws Exception{
  Bitmap foto=lerFoto();
  Bitmap quadro=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888); Canvas c=new Canvas(quadro);
  c.drawColor(Color.BLACK);
  float escala=Math.min((float)W/foto.getWidth(),(float)H/foto.getHeight());
  float larg=foto.getWidth()*escala, alt=foto.getHeight()*escala;
  RectF dest=new RectF((W-larg)/2f,(H-alt)/2f,(W+larg)/2f,(H+alt)/2f);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG); c.drawBitmap(foto,null,dest,p);
  if(texto!=null&&!texto.isEmpty())desenharRodape(c,texto);
  foto.recycle(); return quadro;
 }
 Bitmap lerFoto()throws Exception{
  BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
  try(InputStream in=getContentResolver().openInputStream(fotoUri)){BitmapFactory.decodeStream(in,null,o);}
  if(o.outWidth<=0)throw new Exception("Não consegui ler essa foto. Tente outra.");
  int amostra=1; while(o.outWidth/(amostra*2)>=W&&o.outHeight/(amostra*2)>=H)amostra*=2;
  BitmapFactory.Options o2=new BitmapFactory.Options(); o2.inSampleSize=amostra;
  Bitmap bmp; try(InputStream in=getContentResolver().openInputStream(fotoUri)){bmp=BitmapFactory.decodeStream(in,null,o2);}
  if(bmp==null)throw new Exception("Não consegui ler essa foto. Tente outra.");
  if(Build.VERSION.SDK_INT>=24){try(InputStream in=getContentResolver().openInputStream(fotoUri)){
   ExifInterface ex=new ExifInterface(in); int ori=ex.getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
   int graus=ori==ExifInterface.ORIENTATION_ROTATE_90?90:ori==ExifInterface.ORIENTATION_ROTATE_180?180:ori==ExifInterface.ORIENTATION_ROTATE_270?270:0;
   if(graus!=0){Matrix m=new Matrix();m.postRotate(graus);Bitmap r=Bitmap.createBitmap(bmp,0,0,bmp.getWidth(),bmp.getHeight(),m,true);bmp.recycle();bmp=r;}
  }catch(Exception ignored){}}
  return bmp;
 }
 void desenharRodape(Canvas c,String texto){
  Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); tp.setColor(Color.WHITE); tp.setTypeface(Typeface.DEFAULT_BOLD);
  tp.setTextAlign(Paint.Align.CENTER); tp.setShadowLayer(6,0,3,Color.BLACK);
  // Todo o texto colado tem que caber: a faixa cresce para cima e a letra
  // diminui sozinha até caber inteiro, sem cortar nenhuma linha.
  float maxLargura=W-56;
  float tamanho=48f; List<String> linhas=null; float alturaLinha=0, margem=0, faixa=0;
  while(true){
   tp.setTextSize(tamanho);
   linhas=quebrar(texto,tp,maxLargura);
   Paint.FontMetrics fm=tp.getFontMetrics();
   alturaLinha=(fm.descent-fm.ascent)*1.05f;
   margem=Math.max(14f,tamanho*0.45f);
   faixa=linhas.size()*alturaLinha+2*margem;
   // Texto curto: faixa discreta no rodapé. Texto comprido: a faixa pode
   // subir mais e a letra diminuir mais, para nunca cortar o fim.
   float alturaMaxima=tamanho>=26f?H*0.40f:(tamanho>=18f?H*0.62f:H*0.90f);
   if(faixa<=alturaMaxima||tamanho<=10f)break;
   tamanho-=2f;
  }
  if(faixa>H)faixa=H;
  Paint fundo=new Paint(); fundo.setColor(Color.argb(170,0,0,0));
  c.drawRect(0,H-faixa,W,H,fundo);
  Paint.FontMetrics fm=tp.getFontMetrics();
  float y=H-faixa+margem-fm.ascent;
  for(String linha:linhas){if(!linha.isEmpty())c.drawText(linha,W/2f,y,tp);y+=alturaLinha;}
 }
 List<String> quebrar(String texto,Paint p,float max){
  List<String> linhas=new ArrayList<>();
  for(String paragrafo:texto.split("\n",-1)){
   String limpo=paragrafo.trim();
   if(limpo.isEmpty()){linhas.add("");continue;}
   StringBuilder atual=new StringBuilder();
   for(String palavra:limpo.split("\\s+")){
    // Palavra comprida demais para a largura: parte em pedaços que caibam.
    while(p.measureText(palavra)>max){
     int n=Math.max(1,p.breakText(palavra,true,max,null));
     if(atual.length()>0){linhas.add(atual.toString());atual=new StringBuilder();}
     linhas.add(palavra.substring(0,n)); palavra=palavra.substring(n);
    }
    String teste=atual.length()==0?palavra:atual+" "+palavra;
    if(p.measureText(teste)<=max)atual=new StringBuilder(teste);
    else{if(atual.length()>0)linhas.add(atual.toString());atual=new StringBuilder(palavra);}
   }
   if(atual.length()>0)linhas.add(atual.toString());
  }
  while(linhas.size()>1&&linhas.get(linhas.size()-1).isEmpty())linhas.remove(linhas.size()-1);
  while(linhas.size()>1&&linhas.get(0).isEmpty())linhas.remove(0);
  if(linhas.isEmpty())linhas.add("");
  return linhas;
 }

 Trilha transcodificarAudio()throws Exception{
  MediaExtractor ex=new MediaExtractor(); ex.setDataSource(this,musicaUri,null);
  int faixa=-1; MediaFormat formatoEntrada=null;
  for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);
   if(mime!=null&&mime.startsWith("audio/")){faixa=i;formatoEntrada=f;break;}}
  if(faixa<0){ex.release();throw new Exception("Não achei áudio nessa música. Tente outra.");}
  ex.selectTrack(faixa);
  long duracaoTotal=formatoEntrada.containsKey(MediaFormat.KEY_DURATION)?formatoEntrada.getLong(MediaFormat.KEY_DURATION):0;
  MediaCodec dec=MediaCodec.createDecoderByType(formatoEntrada.getString(MediaFormat.KEY_MIME));
  dec.configure(formatoEntrada,null,null,0); dec.start();
  MediaFormat formatoSaida=MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC,44100,2);
  formatoSaida.setInteger(MediaFormat.KEY_BIT_RATE,128000);
  formatoSaida.setInteger(MediaFormat.KEY_AAC_PROFILE,MediaCodecInfo.CodecProfileLevel.AACObjectLC);
  formatoSaida.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE,16384);
  MediaCodec enc=MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
  enc.configure(formatoSaida,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE); enc.start();
  Trilha trilha=new Trilha();
  int taxaEntrada=formatoEntrada.containsKey(MediaFormat.KEY_SAMPLE_RATE)?formatoEntrada.getInteger(MediaFormat.KEY_SAMPLE_RATE):44100;
  int canaisEntrada=formatoEntrada.containsKey(MediaFormat.KEY_CHANNEL_COUNT)?formatoEntrada.getInteger(MediaFormat.KEY_CHANNEL_COUNT):2;
  Reamostrador ream=new Reamostrador(taxaEntrada,canaisEntrada);
  MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
  boolean fimEntrada=false,fimDec=false,fimEnc=false; long amostrasSaida=0;
  ArrayDeque<byte[]> filaPcm=new ArrayDeque<>();
  try{
   while(!fimEnc){
    if(!fimEntrada){int idx=dec.dequeueInputBuffer(10000);
     if(idx>=0){ByteBuffer buf=dec.getInputBuffer(idx);int n=ex.readSampleData(buf,0);
      if(n<0){dec.queueInputBuffer(idx,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);fimEntrada=true;}
      else{dec.queueInputBuffer(idx,0,n,ex.getSampleTime(),0);ex.advance();}}}
    if(!fimDec){int idx=dec.dequeueOutputBuffer(info,10000);
     if(idx==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){MediaFormat f=dec.getOutputFormat();
      if(f.containsKey(MediaFormat.KEY_SAMPLE_RATE))ream.taxa=f.getInteger(MediaFormat.KEY_SAMPLE_RATE);
      if(f.containsKey(MediaFormat.KEY_CHANNEL_COUNT))ream.canais=f.getInteger(MediaFormat.KEY_CHANNEL_COUNT);}
     else if(idx>=0){ByteBuffer buf=dec.getOutputBuffer(idx);
      if(info.size>0&&buf!=null){buf.position(info.offset);buf.limit(info.offset+info.size);
       byte[] pcm=new byte[info.size];buf.get(pcm);byte[] convertido=ream.converter(pcm);
       if(convertido.length>0)filaPcm.add(convertido);
       if(duracaoTotal>0)progresso(5+(int)(55*Math.min(1.0,(double)info.presentationTimeUs/duracaoTotal)));}
      dec.releaseOutputBuffer(idx,false);
      if((info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0){fimDec=true;byte[] resto=ream.finalizar();if(resto.length>0)filaPcm.add(resto);}}}
    // alimenta o codificador AAC
    int idxEnc=enc.dequeueInputBuffer(10000);
    if(idxEnc>=0){ByteBuffer buf=enc.getInputBuffer(idxEnc);buf.clear();
     if(!filaPcm.isEmpty()){byte[] pcm=filaPcm.poll();int n=Math.min(pcm.length,buf.capacity());
      buf.put(pcm,0,n); if(n<pcm.length)filaPcm.addFirst(Arrays.copyOfRange(pcm,n,pcm.length));
      long pts=amostrasSaida*1000000L/44100; amostrasSaida+=n/4;
      enc.queueInputBuffer(idxEnc,0,n,pts,0);}
     else if(fimDec){enc.queueInputBuffer(idxEnc,0,0,amostrasSaida*1000000L/44100,MediaCodec.BUFFER_FLAG_END_OF_STREAM);}
     else enc.queueInputBuffer(idxEnc,0,0,amostrasSaida*1000000L/44100,0);}
    int idxOut=enc.dequeueOutputBuffer(info,10000);
    if(idxOut==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED)trilha.formato=enc.getOutputFormat();
    else if(idxOut>=0){ByteBuffer buf=enc.getOutputBuffer(idxOut);
     if(info.size>0&&buf!=null&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
      buf.position(info.offset);buf.limit(info.offset+info.size);byte[] d=new byte[info.size];buf.get(d);
      trilha.amostras.add(new Amostra(d,info.presentationTimeUs,info.flags,false));
      trilha.duracaoUs=Math.max(trilha.duracaoUs,info.presentationTimeUs+23220);}
     enc.releaseOutputBuffer(idxOut,false);
     if((info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0)fimEnc=true;}
   }
  }finally{try{dec.stop();}catch(Exception ignored){}dec.release();try{enc.stop();}catch(Exception ignored){}enc.release();ex.release();}
  if(trilha.formato==null||trilha.amostras.isEmpty())throw new Exception("Não consegui converter essa música. Tente outra.");
  return trilha;
 }
 static class Reamostrador{
  int taxa,canais; double pos=0; short[] anterior=null;
  Reamostrador(int t,int c){taxa=t>0?t:44100;canais=c>0?c:2;}
  byte[] converter(byte[] pcm){return converter(pcm,false);}
  byte[] finalizar(){return anterior==null?new byte[0]:converter(new byte[0],true);}
  byte[] converter(byte[] pcm,boolean fim){
   int quadros=pcm.length/(2*canais); short[] atual=new short[quadros*2];
   for(int i=0;i<quadros;i++){short l=ler(pcm,i*canais);short r=canais>1?ler(pcm,i*canais+1):l;atual[i*2]=l;atual[i*2+1]=r;}
   short[] tudo; if(anterior!=null){tudo=new short[anterior.length+atual.length];System.arraycopy(anterior,0,tudo,0,anterior.length);System.arraycopy(atual,0,tudo,anterior.length,atual.length);}
   else tudo=atual;
   int totalQuadros=tudo.length/2; if(totalQuadros<2&&!fim){anterior=tudo;return new byte[0];}
   double passo=(double)taxa/44100.0; ByteArrayOutputStream out=new ByteArrayOutputStream();
   double limite=fim?totalQuadros-1:totalQuadros-2;
   while(pos<=limite){int i=(int)Math.floor(pos);double frac=pos-i;int j=Math.min(i+1,totalQuadros-1);
    for(int ch=0;ch<2;ch++){double v=tudo[i*2+ch]*(1-frac)+tudo[j*2+ch]*frac;short s=(short)Math.max(-32768,Math.min(32767,Math.round(v)));out.write(s&0xff);out.write((s>>8)&0xff);}
    pos+=passo;}
   int consumidos=Math.min((int)Math.floor(pos),totalQuadros-1);
   if(consumidos>0&&!fim){anterior=Arrays.copyOfRange(tudo,consumidos*2,tudo.length);pos-=consumidos;}
   else anterior=fim?null:tudo;
   return out.toByteArray();
  }
  short ler(byte[] b,int amostra){int i=amostra*2;if(i+1>=b.length)return 0;return (short)((b[i]&0xff)|(b[i+1]<<8));}
 }

 Trilha codificarVideo(Bitmap quadro,long durUs)throws Exception{
  MediaCodec enc=MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
  int formatoCor=escolherFormatoCor(enc);
  MediaFormat f=MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC,W,H);
  f.setInteger(MediaFormat.KEY_COLOR_FORMAT,formatoCor);
  f.setInteger(MediaFormat.KEY_BIT_RATE,2000000);
  f.setInteger(MediaFormat.KEY_FRAME_RATE,FPS);
  f.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,5);
  enc.configure(f,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE); enc.start();
  byte[] yuv=paraYuv(quadro,formatoCor); quadro.recycle();
  Trilha trilha=new Trilha(); MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
  long totalQuadros=Math.max(1,(durUs*FPS+999999)/1000000);
  long enviados=0; boolean fim=false;
  try{
   while(!fim){
    if(enviados<=totalQuadros){int idx=enc.dequeueInputBuffer(10000);
     if(idx>=0){ByteBuffer buf=enc.getInputBuffer(idx);buf.clear();
      if(enviados<totalQuadros){buf.put(yuv);enc.queueInputBuffer(idx,0,yuv.length,enviados*1000000L/FPS,0);enviados++;
       progresso(60+(int)(35*enviados/totalQuadros));}
      else{enc.queueInputBuffer(idx,0,0,totalQuadros*1000000L/FPS,MediaCodec.BUFFER_FLAG_END_OF_STREAM);enviados++;}}}
    int idxOut=enc.dequeueOutputBuffer(info,10000);
    if(idxOut==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED)trilha.formato=enc.getOutputFormat();
    else if(idxOut>=0){ByteBuffer buf=enc.getOutputBuffer(idxOut);
     if(info.size>0&&buf!=null&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
      buf.position(info.offset);buf.limit(info.offset+info.size);byte[] d=new byte[info.size];buf.get(d);
      trilha.amostras.add(new Amostra(d,info.presentationTimeUs,info.flags,true));}
     enc.releaseOutputBuffer(idxOut,false);
     if((info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0)fim=true;}
   }
  }finally{try{enc.stop();}catch(Exception ignored){}enc.release();}
  if(trilha.formato==null||trilha.amostras.isEmpty())throw new Exception("Não consegui gerar a imagem do vídeo nesse celular.");
  return trilha;
 }
 int escolherFormatoCor(MediaCodec enc){
  try{MediaCodecInfo.CodecCapabilities cap=enc.getCodecInfo().getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC);
   boolean planar=false,semi=false;
   for(int c:cap.colorFormats){if(c==MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar)planar=true;
    if(c==MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar)semi=true;}
   if(semi)return MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar;
   if(planar)return MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar;
  }catch(Exception ignored){}
  return MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar;
 }
 byte[] paraYuv(Bitmap bmp,int formatoCor){
  int[] pixels=new int[W*H]; bmp.getPixels(pixels,0,W,0,0,W,H);
  boolean semi=formatoCor==MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar;
  byte[] yuv=new byte[W*H*3/2]; int posY=0,posUV=W*H;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int px=pixels[y*W+x];int r=(px>>16)&0xff,g=(px>>8)&0xff,b=px&0xff;
   int yy=((66*r+129*g+25*b+128)>>8)+16;
   yuv[posY++]=(byte)Math.max(0,Math.min(255,yy));
   if(y%2==0&&x%2==0){
    int u=((-38*r-74*g+112*b+128)>>8)+128;
    int v=((112*r-94*g-18*b+128)>>8)+128;
    u=Math.max(0,Math.min(255,u));v=Math.max(0,Math.min(255,v));
    if(semi){yuv[posUV++]=(byte)u;yuv[posUV++]=(byte)v;}
    else{int indice=(y/2)*(W/2)+(x/2);yuv[W*H+indice]=(byte)u;yuv[W*H+W*H/4+indice]=(byte)v;}
   }
  }
  return yuv;
 }
 void juntar(File destino,Trilha video,Trilha audio)throws Exception{
  MediaMuxer mux=new MediaMuxer(destino.getAbsolutePath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
  try{int faixaVideo=mux.addTrack(video.formato);int faixaAudio=mux.addTrack(audio.formato);mux.start();
   List<Amostra> todas=new ArrayList<>();todas.addAll(video.amostras);todas.addAll(audio.amostras);
   Collections.sort(todas,(a,b)->Long.compare(a.pts,b.pts));
   MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
   for(Amostra a:todas){ByteBuffer buf=ByteBuffer.wrap(a.dados);info.set(0,a.dados.length,a.pts,a.flags);
    mux.writeSampleData(a.video?faixaVideo:faixaAudio,buf,info);}
   mux.stop();
  }finally{mux.release();}
 }
 Uri salvar(File tmp)throws Exception{
  String nome="foto-video-"+new SimpleDateFormat("yyyyMMdd-HHmmss",Locale.US).format(new Date())+".mp4";
  if(Build.VERSION.SDK_INT>=29){
   ContentValues v=new ContentValues();v.put(MediaStore.Video.Media.DISPLAY_NAME,nome);
   v.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");
   v.put(MediaStore.Video.Media.RELATIVE_PATH,Environment.DIRECTORY_MOVIES+"/Foto Vídeo Acessível");
   v.put(MediaStore.Video.Media.IS_PENDING,1);
   Uri u=getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,v);
   if(u==null)throw new Exception("Não consegui salvar o vídeo na galeria.");
   try(OutputStream out=getContentResolver().openOutputStream(u);InputStream in=new FileInputStream(tmp)){
    byte[] buf=new byte[65536];int n;while((n=in.read(buf))>0)out.write(buf,0,n);}
   ContentValues pronto=new ContentValues();pronto.put(MediaStore.Video.Media.IS_PENDING,0);
   getContentResolver().update(u,pronto,null,null);return u;
  }else{
   File pasta=getExternalFilesDir(null);File destino=new File(pasta,nome);
   try(OutputStream out=new FileOutputStream(destino);InputStream in=new FileInputStream(tmp)){
    byte[] buf=new byte[65536];int n;while((n=in.read(buf))>0)out.write(buf,0,n);}
   return Uri.parse("content://br.com.marciano.fotovideo.fileprovider/"+nome);
  }
 }
}
