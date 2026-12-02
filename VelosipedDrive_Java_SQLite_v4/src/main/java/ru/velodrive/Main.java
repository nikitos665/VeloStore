package ru.velodrive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class Main {
    static final Color PURPLE = Color.decode("#6A5ACD");
    static final Color ACCENT = Color.decode("#4B0082");
    static final Color DISCOUNT = Color.decode("#483D8B");
    static Connection db;
    static User current;
    record User(int id, String name, String role) {}
    static void initDb() throws Exception {
        Path dir=Path.of(System.getProperty("user.home"),".velodrive");
        Files.createDirectories(dir);
        Path file=dir.resolve("velodrive.sqlite");
        boolean fresh=!Files.exists(file);
        db=DriverManager.getConnection("jdbc:sqlite:"+file);
        Path imageDir=dir.resolve("images"); Files.createDirectories(imageDir);
        try(var stream=Main.class.getResourceAsStream("/images/picture.png")){if(stream!=null)Files.copy(stream,imageDir.resolve("picture.png"),StandardCopyOption.REPLACE_EXISTING);}
        for(int n=1;n<=10;n++){String fn=n+".JPG";try(var stream=Main.class.getResourceAsStream("/images/"+fn)){if(stream!=null)Files.copy(stream,imageDir.resolve(n+".jpg"),StandardCopyOption.REPLACE_EXISTING);}}
        try(Statement st=db.createStatement()){st.execute("PRAGMA foreign_keys=ON");}
        boolean needSeed = fresh;
        try (Statement check = db.createStatement();
             ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='products'")) {
            needSeed = needSeed || !rs.next() || rs.getInt(1) == 0;
        }
        if (!needSeed) {
            try (Statement check = db.createStatement();
                 ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM products")) {
                needSeed = !rs.next() || rs.getInt(1) == 0;
            } catch (SQLException ex) {
                needSeed = true;
            }
        }
        if (needSeed) {
            try (InputStream in = Main.class.getResourceAsStream("/seed.sql")) {
                if (in == null) throw new IOException("Не найден ресурс src/main/resources/seed.sql");
                String script = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                db.setAutoCommit(false);
                try {
                    for (String part : script.split(";")) {
                        if (!part.isBlank()) {
                            try (Statement st = db.createStatement()) { st.execute(part); }
                        }
                    }
                    db.commit();
                } catch (Exception ex) {
                    db.rollback();
                    throw ex;
                } finally {
                    db.setAutoCommit(true);
                }
            }
        }
    }
    static void style(Component c){c.setFont(new Font("Arial",Font.PLAIN,14));}
    static JButton btn(String s){JButton b=new JButton(s);style(b);b.setBackground(PURPLE);b.setForeground(Color.WHITE);b.setFocusPainted(false);return b;}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{initDb(); UIManager.put("OptionPane.messageFont",new Font("Arial",0,14));UIManager.put("OptionPane.buttonFont",new Font("Arial",0,14));new LoginFrame().setVisible(true);}catch(Exception e){error(e);}});}
    static void error(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Ошибка",JOptionPane.ERROR_MESSAGE);}
    static class LoginFrame extends JFrame{
        JTextField login=new JTextField(20); JPasswordField password=new JPasswordField(20);
        LoginFrame(){super("ВелосипедДрайв — Авторизация");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(480,390);setLocationRelativeTo(null);
            JPanel p=new JPanel(new GridBagLayout());p.setBackground(Color.WHITE);p.setBorder(new EmptyBorder(20,35,20,35));GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(8,8,8,8);g.fill=GridBagConstraints.HORIZONTAL;
            JLabel logo=new JLabel("ВелосипедДрайв",SwingConstants.CENTER);logo.setFont(new Font("Arial",Font.BOLD,25));logo.setForeground(ACCENT);
            try{ImageIcon ic=new ImageIcon(getClass().getResource("/images/icon.png"));if(ic.getIconWidth()>0){logo.setIcon(ic);logo.setText("");}}catch(Exception ignored){}
            g.gridx=0;g.gridy=0;g.gridwidth=2;p.add(logo,g);g.gridwidth=1;
            g.gridy++;p.add(new JLabel("Логин:"),g);g.gridx=1;p.add(login,g);g.gridx=0;g.gridy++;p.add(new JLabel("Пароль:"),g);g.gridx=1;p.add(password,g);
            JButton enter=btn("Войти"),guest=btn("Продолжить как гость");g.gridx=0;g.gridy++;p.add(enter,g);g.gridx=1;p.add(guest,g);add(p);
            enter.addActionListener(e->authenticate());guest.addActionListener(e->{dispose();new MainFrame(null).setVisible(true);});
            getRootPane().setDefaultButton(enter);
        }
        void authenticate(){try(PreparedStatement ps=db.prepareStatement("SELECT u.id,u.full_name,r.name FROM users u JOIN roles r ON r.id=u.role_id WHERE u.login=? AND u.password=?")){
            ps.setString(1,login.getText().trim());ps.setString(2,new String(password.getPassword()));
            try(ResultSet rs=ps.executeQuery()){if(rs.next()){current=new User(rs.getInt(1),rs.getString(2),rs.getString(3));dispose();new MainFrame(current).setVisible(true);}else JOptionPane.showMessageDialog(this,"Проверьте логин и пароль.","Ошибка авторизации",JOptionPane.WARNING_MESSAGE);}
        }catch(Exception ex){error(ex);}}
    }
    static class MainFrame extends JFrame{
        final User user; JTable table; DefaultTableModel model; JTextField search=new JTextField(22); JComboBox<String> discount=new JComboBox<>(new String[]{"Все диапазоны","0–11,99%","12–18,99%","19% и более"});
        JComboBox<String> sort=new JComboBox<>(new String[]{"Без сортировки","Количество: по возрастанию","Количество: по убыванию","Цена: по возрастанию","Цена: по убыванию","Скидка: по возрастанию","Скидка: по убыванию"});
        boolean privileged;
        MainFrame(User u){super("ВелосипедДрайв — Товары");user=u;privileged=u!=null&&(u.role.equals("Менеджер")||u.role.equals("Администратор"));
            setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1180,720);setLocationRelativeTo(null);setLayout(new BorderLayout(8,8));
            JPanel top=new JPanel(new BorderLayout());top.setBackground(Color.WHITE);top.setBorder(new EmptyBorder(10,14,4,14));
            JLabel title=new JLabel("ВелосипедДрайв | Каталог товаров");title.setFont(new Font("Arial",Font.BOLD,21));title.setForeground(ACCENT);top.add(title,BorderLayout.WEST);
            JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT));right.setBackground(Color.WHITE);right.add(new JLabel(u==null?"Гость":u.name+" ("+u.role+")"));JButton logout=btn("На экран входа");right.add(logout);logout.addActionListener(e->{dispose();current=null;new LoginFrame().setVisible(true);});top.add(right,BorderLayout.EAST);add(top,BorderLayout.NORTH);
            String[] cols={"Артикул","Наименование","Категория","Описание","Производитель","Поставщик","Цена","Ед.","На складе","Скидка","Фото","ID"};
            model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
            table=new JTable(model);table.setRowHeight(82);table.setFont(new Font("Arial",0,12));table.getTableHeader().setFont(new Font("Arial",Font.BOLD,12));table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            int[] widths={80,220,150,260,110,110,85,45,75,65,90,0};for(int i=0;i<widths.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);table.getColumnModel().getColumn(11).setMinWidth(0);table.getColumnModel().getColumn(11).setMaxWidth(0);table.getColumnModel().getColumn(11).setWidth(0);
            table.setDefaultRenderer(Object.class,new ProductRenderer());add(new JScrollPane(table),BorderLayout.CENTER);
            JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setBackground(Color.WHITE);bottom.setBorder(new EmptyBorder(4,10,10,10));
            if(privileged){bottom.add(new JLabel("Поиск:"));bottom.add(search);bottom.add(new JLabel("Скидка:"));bottom.add(discount);bottom.add(new JLabel("Сортировка:"));bottom.add(sort);}
            if(u!=null&&u.role.equals("Администратор")){JButton add=btn("Добавить товар"),edit=btn("Редактировать"),del=btn("Удалить");bottom.add(add);bottom.add(edit);bottom.add(del);add.addActionListener(e->productDialog(null));edit.addActionListener(e->editProduct());del.addActionListener(e->deleteProduct());}
            if(privileged){JButton orders=btn("Заказы");bottom.add(orders);orders.addActionListener(e->new OrdersFrame(user).setVisible(true));}
            add(bottom,BorderLayout.SOUTH);
            search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){loadProducts();}public void removeUpdate(javax.swing.event.DocumentEvent e){loadProducts();}public void changedUpdate(javax.swing.event.DocumentEvent e){loadProducts();}});
            discount.addActionListener(e->loadProducts());sort.addActionListener(e->loadProducts());loadProducts();
        }
        void loadProducts(){try{model.setRowCount(0);StringBuilder sql=new StringBuilder("SELECT p.id,p.article,p.name,c.name,p.description,m.name,s.name,p.price,u.name,p.stock,p.discount,p.image_path FROM products p LEFT JOIN categories c ON c.id=p.category_id LEFT JOIN manufacturers m ON m.id=p.manufacturer_id LEFT JOIN suppliers s ON s.id=p.supplier_id LEFT JOIN units u ON u.id=p.unit_id WHERE 1=1");
            List<Object> args=new ArrayList<>();if(privileged&&!search.getText().isBlank()){sql.append(" AND (p.article LIKE ? OR p.name LIKE ? OR c.name LIKE ? OR p.description LIKE ? OR m.name LIKE ? OR s.name LIKE ? OR u.name LIKE ?)");for(int i=0;i<7;i++)args.add("%"+search.getText().trim()+"%");}
            if(privileged){int d=discount.getSelectedIndex();if(d==1)sql.append(" AND p.discount>=0 AND p.discount<12");if(d==2)sql.append(" AND p.discount>=12 AND p.discount<19");if(d==3)sql.append(" AND p.discount>=19");String[] order={"","p.stock ASC","p.stock DESC","p.price ASC","p.price DESC","p.discount ASC","p.discount DESC"};String selectedOrder=order[sort.getSelectedIndex()];if(!selectedOrder.isBlank())sql.append(" ORDER BY ").append(selectedOrder);}else sql.append(" ORDER BY p.id");
            try(PreparedStatement ps=db.prepareStatement(sql.toString())){for(int i=0;i<args.size();i++)ps.setObject(i+1,args.get(i));try(ResultSet rs=ps.executeQuery()){while(rs.next())model.addRow(new Object[]{rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),rs.getDouble(8),rs.getString(9),rs.getInt(10),rs.getDouble(11),rs.getString(12),rs.getInt(1)});}}
        }catch(Exception e){error(e);}}
        void editProduct(){int r=table.getSelectedRow();if(r<0){warnSelect();return;}productDialog((Integer)model.getValueAt(r,11));}
        void deleteProduct(){int r=table.getSelectedRow();if(r<0){warnSelect();return;}String art=(String)model.getValueAt(r,0);if(JOptionPane.showConfirmDialog(this,"Удалить товар "+art+"?","Подтверждение",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try(PreparedStatement ps=db.prepareStatement("DELETE FROM products WHERE article=? AND NOT EXISTS(SELECT 1 FROM order_items oi WHERE oi.product_id=products.id)")){ps.setString(1,art);int n=ps.executeUpdate();if(n==0)JOptionPane.showMessageDialog(this,"Товар присутствует в заказе и не может быть удалён.","Удаление запрещено",JOptionPane.WARNING_MESSAGE);loadProducts();}catch(Exception e){error(e);}}
        void warnSelect(){JOptionPane.showMessageDialog(this,"Сначала выберите строку товара.","Внимание",JOptionPane.WARNING_MESSAGE);}
        void productDialog(Integer id){new ProductDialog(this,id).setVisible(true);loadProducts();}
        class ProductRenderer extends DefaultTableCellRenderer{
            public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){JLabel l=(JLabel)super.getTableCellRendererComponent(t,v,selected,focus,row,col);int stock=(int)t.getValueAt(row,8);double disc=(double)t.getValueAt(row,9);if(!selected){if(stock==0)l.setBackground(new Color(220,220,220));else if(disc>15)l.setBackground(DISCOUNT);else l.setBackground(Color.WHITE);l.setForeground(disc>15&&stock>0?Color.WHITE:Color.BLACK);}if(col==6){double price=(double)v;String val=String.format(java.util.Locale.US,"%.2f",price);if(disc>0){l.setText("<html><font color='red'><strike>"+val+"</strike></font> <font color='black'>"+String.format(java.util.Locale.US,"%.2f",price*(100-disc)/100)+"</font></html>");}else l.setText(val);}if(col==10){String path=String.valueOf(v);File f=new File(System.getProperty("user.home"),".velodrive/images/"+path);if(!f.exists())f=new File(System.getProperty("user.home"),".velodrive/images/picture.png");if(f.exists()){ImageIcon icon=new ImageIcon(new ImageIcon(f.getPath()).getImage().getScaledInstance(82,60,Image.SCALE_SMOOTH));l.setText("");l.setIcon(icon);}else l.setText("Фото");}else l.setIcon(null);return l;}
        }
    }
    static class ProductDialog extends JDialog{
        JTextField article=new JTextField(16),name=new JTextField(24),price=new JTextField(12),stock=new JTextField(8),discount=new JTextField(8),description=new JTextField(24),image=new JTextField(20);
        JComboBox<String> category=new JComboBox<>(),supplier=new JComboBox<>(),manufacturer=new JComboBox<>(),unit=new JComboBox<>();
        int id; MainFrame parent;
        ProductDialog(MainFrame p,Integer productId){super(p,productId==null?"Добавление товара":"Редактирование товара",true);parent=p;id=productId==null?0:productId;setSize(620,560);setLocationRelativeTo(p);setLayout(new BorderLayout());JPanel form=new JPanel(new GridLayout(0,2,8,8));form.setBorder(new EmptyBorder(15,15,15,15));
            addField(form,"Артикул",article);addField(form,"Наименование",name);fillCombo(category,"categories");fillCombo(supplier,"suppliers");fillCombo(manufacturer,"manufacturers");fillCombo(unit,"units");addField(form,"Категория",category);addField(form,"Поставщик",supplier);addField(form,"Производитель",manufacturer);addField(form,"Единица измерения",unit);addField(form,"Цена",price);addField(form,"Количество на складе",stock);addField(form,"Скидка (%)",discount);addField(form,"Описание",description);addField(form,"Файл фото",image);
            JButton choose=btn("Выбрать фото");choose.addActionListener(e->{JFileChooser fc=new JFileChooser();if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)image.setText(fc.getSelectedFile().getAbsolutePath());});form.add(choose);JButton save=btn("Сохранить");form.add(save);add(new JScrollPane(form));save.addActionListener(e->save());
            if(id>0)load();
        }
        void addField(JPanel p,String label,JComponent c){p.add(new JLabel(label));p.add(c);}
        void fillCombo(JComboBox<String> c,String table){try(Statement st=db.createStatement();ResultSet rs=st.executeQuery("SELECT name FROM "+table+" ORDER BY name")){while(rs.next())c.addItem(rs.getString(1));}catch(Exception e){error(e);}}
        void load(){try(PreparedStatement ps=db.prepareStatement("SELECT article,name,price,stock,discount,description,image_path,(SELECT name FROM categories WHERE id=category_id),(SELECT name FROM suppliers WHERE id=supplier_id),(SELECT name FROM manufacturers WHERE id=manufacturer_id),(SELECT name FROM units WHERE id=unit_id) FROM products WHERE id=?")){ps.setInt(1,id);try(ResultSet r=ps.executeQuery()){if(r.next()){article.setText(r.getString(1));article.setEditable(true);name.setText(r.getString(2));price.setText(r.getString(3));stock.setText(r.getString(4));discount.setText(r.getString(5));description.setText(r.getString(6));image.setText(r.getString(7));category.setSelectedItem(r.getString(8));supplier.setSelectedItem(r.getString(9));manufacturer.setSelectedItem(r.getString(10));unit.setSelectedItem(r.getString(11));}}}catch(Exception e){error(e);}}
        void save(){try{double pr=Double.parseDouble(price.getText().replace(',','.'));int st=Integer.parseInt(stock.getText());double d=Double.parseDouble(discount.getText().replace(',','.'));if(pr<0||st<0||d<0||d>100)throw new IllegalArgumentException("Цена, остаток и скидка должны быть неотрицательными; скидка не более 100%.");String img=image.getText().trim();
            if(!img.isBlank()&&Files.exists(Path.of(img))){Path dest=Path.of(System.getProperty("user.home"),".velodrive","images");Files.createDirectories(dest);String ext=img.toLowerCase().endsWith(".png")?".png":".jpg";Path target=dest.resolve("product_"+(id==0?article.getText().trim():id)+ext);javax.imageio.ImageIO.write(javax.imageio.ImageIO.read(new File(img)),"jpg",target.toFile());img=target.toString();}
            String sql=id==0?"INSERT INTO products(article,name,category_id,supplier_id,manufacturer_id,unit_id,price,stock,discount,description,image_path) VALUES(?,?,(SELECT id FROM categories WHERE name=?),(SELECT id FROM suppliers WHERE name=?),(SELECT id FROM manufacturers WHERE name=?),(SELECT id FROM units WHERE name=?),?,?,?,?,?)":"UPDATE products SET article=?,name=?,category_id=(SELECT id FROM categories WHERE name=?),supplier_id=(SELECT id FROM suppliers WHERE name=?),manufacturer_id=(SELECT id FROM manufacturers WHERE name=?),unit_id=(SELECT id FROM units WHERE name=?),price=?,stock=?,discount=?,description=?,image_path=? WHERE id=?";
            try(PreparedStatement ps=db.prepareStatement(sql)){if(id==0)ps.setString(1,article.getText().trim());int i= id==0 ? 2 : 1;if(id>0)ps.setString(i++,article.getText().trim());ps.setString(i++,name.getText().trim());ps.setString(i++,String.valueOf(category.getSelectedItem()));ps.setString(i++,String.valueOf(supplier.getSelectedItem()));ps.setString(i++,String.valueOf(manufacturer.getSelectedItem()));ps.setString(i++,String.valueOf(unit.getSelectedItem()));ps.setDouble(i++,pr);ps.setInt(i++,st);ps.setDouble(i++,d);ps.setString(i++,description.getText());ps.setString(i++,img);if(id>0)ps.setInt(i,id);ps.executeUpdate();}
            dispose();parent.loadProducts();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Проверьте заполнение полей: "+ex.getMessage(),"Ошибка ввода",JOptionPane.ERROR_MESSAGE);}}
    }
    static class OrdersFrame extends JFrame{
        User user;DefaultTableModel model;JTable table;
        OrdersFrame(User u){super("ВелосипедДрайв — Заказы");user=u;setSize(900,520);setLocationRelativeTo(null);setLayout(new BorderLayout());model=new DefaultTableModel(new String[]{"№","Артикулы и количество","Клиент","Статус","Пункт выдачи","Дата заказа","Дата выдачи","Код"},0){public boolean isCellEditable(int r,int c){return false;}};table=new JTable(model);add(new JScrollPane(table),BorderLayout.CENTER);
            JPanel p=new JPanel();if(u.role.equals("Администратор")){JButton add=btn("Добавить заказ"),edit=btn("Редактировать"),del=btn("Удалить");p.add(add);p.add(edit);p.add(del);add.addActionListener(e->orderDialog(null));edit.addActionListener(e->{int r=table.getSelectedRow();if(r>=0)orderDialog((int)model.getValueAt(r,0));});del.addActionListener(e->delete());}add(p,BorderLayout.SOUTH);load();}
        void load(){try{model.setRowCount(0);String q="SELECT o.id,COALESCE((SELECT group_concat(p.article||' × '||oi.quantity, ', ') FROM order_items oi JOIN products p ON p.id=oi.product_id WHERE oi.order_id=o.id),''),COALESCE(c.full_name,''),o.status,pp.address,o.order_date,o.delivery_date,o.pickup_code FROM orders o LEFT JOIN clients c ON c.id=o.client_id LEFT JOIN pickup_points pp ON pp.id=o.pickup_point_id ORDER BY o.id";try(Statement s=db.createStatement();ResultSet r=s.executeQuery(q)){while(r.next()){Object[] a=new Object[8];for(int i=0;i<8;i++)a[i]=r.getObject(i+1);model.addRow(a);}}}catch(Exception e){error(e);}}
        void delete(){int r=table.getSelectedRow();if(r<0)return;if(JOptionPane.showConfirmDialog(this,"Удалить заказ?","Подтверждение",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try(PreparedStatement p=db.prepareStatement("DELETE FROM orders WHERE id=?")){p.setInt(1,(int)model.getValueAt(r,0));p.executeUpdate();load();}catch(Exception e){error(e);}}
        void orderDialog(Integer id){new OrderDialog(this,id).setVisible(true);load();}
    }
    static class OrderDialog extends JDialog{
        OrdersFrame parent;Integer id;JTextField articles=new JTextField(25),client=new JTextField(25),orderDate=new JTextField("2026-12-02"),deliveryDate=new JTextField("2026-12-10"),code=new JTextField(10);
        JComboBox<String> status=new JComboBox<>(new String[]{"Новый","Завершен","Отменен"}),pickup=new JComboBox<>();
        OrderDialog(OrdersFrame p,Integer n){super(p,n==null?"Добавление заказа":"Редактирование заказа",true);parent=p;id=n;setSize(520,380);setLocationRelativeTo(p);setLayout(new BorderLayout());JPanel f=new JPanel(new GridLayout(0,2,8,8));f.setBorder(new EmptyBorder(15,15,15,15));add(f);
            add(f,"Артикулы (артикул, количество; через запятую)",articles);add(f,"Клиент (ФИО)",client);add(f,"Статус",status);try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT address FROM pickup_points ORDER BY id")){while(r.next())pickup.addItem(r.getString(1));}catch(Exception e){error(e);}add(f,"Пункт выдачи",pickup);add(f,"Дата заказа (ГГГГ-ММ-ДД)",orderDate);add(f,"Дата выдачи (ГГГГ-ММ-ДД)",deliveryDate);add(f,"Код получения",code);JButton save=btn("Сохранить");f.add(new JLabel());f.add(save);save.addActionListener(e->save());if(id!=null)load();}
        void add(JPanel p,String l,JComponent c){p.add(new JLabel(l));p.add(c);}
        void load(){try(PreparedStatement p=db.prepareStatement("SELECT o.status,pp.address,o.order_date,o.delivery_date,o.pickup_code,c.full_name,(SELECT group_concat(p.article||', '||oi.quantity, ', ') FROM order_items oi JOIN products p ON p.id=oi.product_id WHERE oi.order_id=o.id) FROM orders o LEFT JOIN pickup_points pp ON pp.id=o.pickup_point_id LEFT JOIN clients c ON c.id=o.client_id WHERE o.id=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next()){status.setSelectedItem(r.getString(1));pickup.setSelectedItem(r.getString(2));orderDate.setText(r.getString(3));deliveryDate.setText(r.getString(4));code.setText(r.getString(5));client.setText(r.getString(6));articles.setText(r.getString(7));}}}catch(Exception e){error(e);}}
        void save(){try{String[] t=articles.getText().split(",");if(t.length%2!=0)throw new Exception("Укажите пары: артикул, количество.");int orderId=id==null?nextId():id;
            try(PreparedStatement p=db.prepareStatement("INSERT OR IGNORE INTO clients(full_name) VALUES(?)")){p.setString(1,client.getText().trim());p.executeUpdate();}
            String sql=id==null?"INSERT INTO orders(id,client_id,status,pickup_point_id,order_date,delivery_date,pickup_code) VALUES(?,(SELECT id FROM clients WHERE full_name=?),?,(SELECT id FROM pickup_points WHERE address=?),?,?,?)":"UPDATE orders SET client_id=(SELECT id FROM clients WHERE full_name=?),status=?,pickup_point_id=(SELECT id FROM pickup_points WHERE address=?),order_date=?,delivery_date=?,pickup_code=? WHERE id=?";
            try(PreparedStatement p=db.prepareStatement(sql)){int i=1;if(id==null)p.setInt(i++,orderId);p.setString(i++,client.getText().trim());p.setString(i++,String.valueOf(status.getSelectedItem()));p.setString(i++,String.valueOf(pickup.getSelectedItem()));p.setString(i++,orderDate.getText().trim());p.setString(i++,deliveryDate.getText().trim());p.setString(i++,code.getText().trim());if(id!=null)p.setInt(i,id);p.executeUpdate();}
            try(PreparedStatement p=db.prepareStatement("DELETE FROM order_items WHERE order_id=?")){p.setInt(1,orderId);p.executeUpdate();}
            for(int i=0;i<t.length;i+=2){String art=t[i].trim();int qty=Integer.parseInt(t[i+1].trim());if(qty<1)throw new Exception("Количество должно быть больше нуля.");try(PreparedStatement p=db.prepareStatement("INSERT INTO order_items(order_id,product_id,quantity) SELECT ?,id,? FROM products WHERE article=?")){p.setInt(1,orderId);p.setInt(2,qty);p.setString(3,art);if(p.executeUpdate()==0)throw new Exception("Не найден товар: "+art);}}
            dispose();parent.load();
        }catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Ошибка заказа",JOptionPane.ERROR_MESSAGE);}}
        int nextId()throws SQLException{try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(MAX(id),0)+1 FROM orders")){r.next();return r.getInt(1);}}
    }
}