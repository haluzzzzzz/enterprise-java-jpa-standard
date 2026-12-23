import sqlite3, re, sys, pathlib, subprocess, os
import tempfile, shutil
root = pathlib.Path(__file__).resolve().parents[1]
work = tempfile.TemporaryDirectory()
for source in (root/"tests/region").glob("*.java"):
    shutil.copy(source, work.name)
for source in (root/"examples/metrics").rglob("*.java"):
    shutil.copy(source, work.name)
shutil.copy(root/"tests/MetricIntegration.java", work.name)
sys.argv[1] = os.pathsep.join(str(pathlib.Path(p).resolve()) for p in sys.argv[1].split(os.pathsep))
os.chdir(work.name)
import atexit
atexit.register(os.chdir, root)
if not __debug__: raise RuntimeError("Enable Python assertions")
cp = "." + os.pathsep + sys.argv[1]
files = sorted(str(p) for p in pathlib.Path(".").glob("*.java"))
subprocess.run(["javac","-encoding","UTF-8","-proc:none","--release","17","-cp",cp,"-d",".",*files],check=True)
output = subprocess.check_output(["java","-ea","-cp",cp,"demo.Probe"],text=True)
print(output)
data,count = [x[4:] for x in output.splitlines() if x.startswith("SQL:")]
db=sqlite3.connect(":memory:")
db.executescript("""
create table purchases(id integer primary key, ownerKey text, region text not null, paidAt integer, cents integer, deleted integer);
create table labels(id integer primary key, purchaseId integer, code text);
insert into purchases values
(1,'alice','East',10,1000,0),(2,'alice','East',11,1000,0),(3,'alice','West',19,2000,0),
(4,'bob','Secret',12,9900,0),(5,'alice','Late',20,9999,0),(6,'alice','Gone',12,9999,1),
(7,'alice','Other',12,9999,0),(8,'alice','Early',9,9999,0);
insert into labels select id,id,'A' from purchases where id<>7;
insert into labels values(9,1,'B'),(10,7,'C');
""")
args=('alice',10,20)
def query(q=data,params=args,offset=0,size=10):
    return db.execute(q,(*params,offset,size)).fetchall()
def total(q=count,params=args):
    return db.execute(q,params).fetchone()[0]
expected=[('East',2000),('West',2000)]
assert query()==expected and total()==2
for page in range(3):
    assert query(offset=page,size=1)==expected[page:page+1]
assert not query(params=('none',10,20)) and total(params=('none',10,20))==0
assert query(params=('bob',10,20))==[('Secret',9900)]
print("Pages, scope, totals and boundaries OK")
join=re.sub(r" and exists\(select .*?\)\)", "",data).replace(" where "," join labels l on l.purchaseId=p1_0.id and l.code in ('A','B') where ")
cases={
'join':query(join),
'distinct amount':query(data.replace('sum(','sum(distinct ')),
'wrong total':total(count.replace('distinct ','')),
'leak':query(data.replace('p1_0.ownerKey=? and ',' '),(10,20)),
'end inclusive':query(data.replace('paidAt<?','paidAt<=?')),
'deleted':query(data.replace('p1_0.deleted=0','1=1')),
'wrong count scope':total(count.replace('p1_0.ownerKey=? and ',' '),(10,20))}
for name,actual in cases.items():
    assert actual!=(2 if isinstance(actual,int) else expected),name
    print('Detected:',name,actual)



# 等额数据无法验证主排序方向。
db.execute('update purchases set cents=3000 where id=3')
assert query()==[('West',3000),('East',2000)]
assert query(size=1)==[('West',3000)]
assert query(offset=1,size=1)==[('East',2000)]
assert query(data.replace(' desc,',' asc,')) != query()
print('Unequal totals and reversed sort detected')
if "--h2" in sys.argv:
    subprocess.run(["java", "-ea", "-cp", cp, "sample.MetricIntegration"], check=True)
os.chdir(root)
work.cleanup()
